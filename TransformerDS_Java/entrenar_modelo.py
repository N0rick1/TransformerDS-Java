
"""Entrenamiento de DistilBERT para MASSIVE en español.

Prueba rápida (3 pasos):
    python entrenar_modelo.py --prueba

Entrenamiento completo:
    python entrenar_modelo.py --completo
"""

import argparse
import json
from pathlib import Path

import numpy as np
import torch

from datasets import load_dataset
from sklearn.metrics import (
    accuracy_score,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
)

from transformers import (
    AutoModelForSequenceClassification,
    AutoTokenizer,
    DataCollatorWithPadding,
    Trainer,
    TrainingArguments,
)

# Carpetas del proyecto.
BASE = Path(__file__).resolve().parent

DATOS = BASE / "data" / "massive-es"

MODELO_BASE = "distilbert/distilbert-base-multilingual-cased"

MODELO_FINAL = BASE / "modelo" / "distilbert-massive-es"


def comprobar_archivos():
    necesarios = [
        DATOS / "train.jsonl",
        DATOS / "validation.jsonl",
        DATOS / "test.jsonl",
        DATOS / "etiquetas.json",
    ]

    faltantes = [
        str(archivo)
        for archivo in necesarios
        if not archivo.is_file()
    ]

    if faltantes:
        raise FileNotFoundError(
            "Faltan archivos de MASSIVE:\n"
            + "\n".join(faltantes)
            + "\nEjecuta preparar_datos.py primero."
        )


def metricas(resultado):
    logits, etiquetas = resultado

    if isinstance(logits, tuple):
        logits = logits[0]

    predicciones = np.argmax(logits, axis=-1)

    return {
        "accuracy": float(
            accuracy_score(etiquetas, predicciones)
        ),
        "f1_macro": float(
            f1_score(
                etiquetas,
                predicciones,
                average="macro",
                zero_division=0,
            )
        ),
        "precision_macro": float(
            precision_score(
                etiquetas,
                predicciones,
                average="macro",
                zero_division=0,
            )
        ),
        "recall_macro": float(
            recall_score(
                etiquetas,
                predicciones,
                average="macro",
                zero_division=0,
            )
        ),
    }


def main():
    parser = argparse.ArgumentParser(
        description="Entrenamiento TransformerDS con MASSIVE"
    )

    modo = parser.add_mutually_exclusive_group(
        required=True
    )

    modo.add_argument(
        "--prueba",
        action="store_true",
        help="Realizar solo 3 pasos de entrenamiento",
    )

    modo.add_argument(
        "--completo",
        action="store_true",
        help="Entrenar y evaluar el modelo completo",
    )

    args = parser.parse_args()

    comprobar_archivos()

    # Comprobar si tenemos GPU.
    usar_gpu = torch.cuda.is_available()

    if usar_gpu:
        print("GPU:", torch.cuda.get_device_name(0))
    else:
        print("GPU no disponible. Se utilizara CPU.")
        print("El entrenamiento completo sera mas lento.")

    # Cargar las intenciones preparadas.
    with (DATOS / "etiquetas.json").open(
        encoding="utf-8"
    ) as archivo:
        etiquetas = json.load(archivo)

    if not isinstance(etiquetas, list) or len(etiquetas) < 2:
        raise ValueError(
            "El archivo etiquetas.json no es valido."
        )

    cantidad_etiquetas = len(etiquetas)

    print("Intenciones:", cantidad_etiquetas)

    # Cargar los datos de MASSIVE.
    archivos = {
        "train": str(DATOS / "train.jsonl"),
        "validation": str(DATOS / "validation.jsonl"),
        "test": str(DATOS / "test.jsonl"),
    }

    datos = load_dataset(
        "json",
        data_files=archivos,
    )

    print("Datos cargados correctamente.")

    # Reducir los datos en modo prueba.
    if args.prueba:
        datos["train"] = datos["train"].select(
            range(min(128, len(datos["train"])))
        )

        datos["validation"] = datos["validation"].select(
            range(min(48, len(datos["validation"])))
        )

    # Cargar DistilBERT multilingue.
    print("Cargando DistilBERT multilingue...")

    tokenizer = AutoTokenizer.from_pretrained(
        MODELO_BASE
    )

    modelo = AutoModelForSequenceClassification.from_pretrained(
        MODELO_BASE,
        num_labels=cantidad_etiquetas,
        problem_type="single_label_classification",
        id2label={
            i: nombre
            for i, nombre in enumerate(etiquetas)
        },
        label2id={
            nombre: i
            for i, nombre in enumerate(etiquetas)
        },
    )

    # Convertir textos a tokens.
    def tokenizar(lote):
        return tokenizer(
            lote["text"],
            truncation=True,
            max_length=128,
        )

    datos = datos.map(
        tokenizar,
        batched=True,
        remove_columns=["text"],
    )

    # Preparar los lotes para el entrenamiento.
    agrupador = DataCollatorWithPadding(
        tokenizer=tokenizer
    )

    carpeta_salida = BASE / "salidas" / (
        "prueba_massive"
        if args.prueba
        else "entrenamiento_massive"
    )

    # Configuracion general.
    opciones = dict(
        output_dir=str(carpeta_salida),
        per_device_train_batch_size=4,
        per_device_eval_batch_size=8,
        gradient_accumulation_steps=4,
        learning_rate=2e-5,
        fp16=usar_gpu,
        report_to="none",
        dataloader_num_workers=0,
        seed=42,
    )

    if args.prueba:
        opciones.update(
            max_steps=3,
            gradient_accumulation_steps=1,
            eval_strategy="no",
            save_strategy="no",
            logging_steps=1,
        )

    else:
        opciones.update(
            num_train_epochs=3,
            eval_strategy="epoch",
            save_strategy="epoch",
            save_total_limit=2,
            load_best_model_at_end=True,
            metric_for_best_model="eval_f1_macro",
            greater_is_better=True,
            logging_steps=50,
            warmup_ratio=0.1,
        )

    # Crear el entrenador.
    entrenador = Trainer(
        model=modelo,
        args=TrainingArguments(**opciones),
        train_dataset=datos["train"],
        eval_dataset=datos["validation"],
        data_collator=agrupador,
        processing_class=tokenizer,
        compute_metrics=None if args.prueba else metricas,
    )

    if args.prueba:
        print("INICIANDO PRUEBA DE MASSIVE")
    else:
        print("INICIANDO ENTRENAMIENTO COMPLETO")

    entrenador.train()

    if args.prueba:
        print("PRUEBA FINALIZADA CORRECTAMENTE")
        print("El modelo definitivo aun no se ha guardado.")
        return

    # Evaluar con datos que no se utilizaron
    # durante el entrenamiento.
    print("Evaluando con el conjunto de prueba...")

    resultado = entrenador.predict(
        datos["test"],
        metric_key_prefix="test",
    )

    resultados = {
        clave: float(valor)
        for clave, valor in resultado.metrics.items()
    }

    logits = resultado.predictions

    if isinstance(logits, tuple):
        logits = logits[0]

    predicciones = np.argmax(logits, axis=-1)

    # Crear la matriz de confusion.
    matriz = confusion_matrix(
        resultado.label_ids,
        predicciones,
        labels=list(range(cantidad_etiquetas)),
    )

    MODELO_FINAL.mkdir(
        parents=True,
        exist_ok=True,
    )

    # Guardar el Transformer entrenado.
    entrenador.save_model(str(MODELO_FINAL))
    tokenizer.save_pretrained(str(MODELO_FINAL))

    # Guardar las etiquetas utilizadas.
    with (MODELO_FINAL / "etiquetas.json").open(
        "w",
        encoding="utf-8",
    ) as archivo:
        json.dump(
            etiquetas,
            archivo,
            ensure_ascii=False,
            indent=2,
        )

    # Guardar las metricas finales.
    with (MODELO_FINAL / "resultados_test.json").open(
        "w",
        encoding="utf-8",
    ) as archivo:
        json.dump(
            resultados,
            archivo,
            ensure_ascii=False,
            indent=2,
        )

    # Guardar la matriz de confusion.
    with (MODELO_FINAL / "matriz_confusion.json").open(
        "w",
        encoding="utf-8",
    ) as archivo:
        json.dump(
            {
                "etiquetas": etiquetas,
                "matriz": matriz.tolist(),
            },
            archivo,
            ensure_ascii=False,
            indent=2,
        )

    print("ENTRENAMIENTO COMPLETADO")
    print("Modelo guardado en:", MODELO_FINAL)

    print(
        "Accuracy:",
        resultados.get("test_accuracy"),
    )

    print(
        "F1 macro:",
        resultados.get("test_f1_macro"),
    )


if __name__ == "__main__":
    main()
