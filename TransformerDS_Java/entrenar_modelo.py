"""Fine-tuning de DistilBERT para GoEmotions (9 etiquetas, multietiqueta).

Ubicar este archivo en D:\\TransformerDS_Java, junto a preparar_datos.py.

Prueba rapida (3 pasos):
    .\\.venv\\Scripts\\python.exe entrenar_modelo.py --prueba

Entrenamiento completo:
    .\\.venv\\Scripts\\python.exe entrenar_modelo.py --completo
"""

import argparse
import json
from pathlib import Path

import numpy as np
import torch
from datasets import load_dataset
from sklearn.metrics import f1_score, precision_score, recall_score
from transformers import (
    AutoModelForSequenceClassification,
    AutoTokenizer,
    Trainer,
    TrainingArguments,
)

BASE = Path(__file__).resolve().parent
DATOS = BASE / "data" / "goemotions-9"
MODELO_BASE = BASE / "modelo" / "huggingface" / "distilbert-base-uncased"
MODELO_FINAL = BASE / "modelo" / "distilbert-emociones"


def comprobar_archivos():
    necesarios = [
        DATOS / "train.jsonl",
        DATOS / "validation.jsonl",
        DATOS / "test.jsonl",
        DATOS / "etiquetas.json",
        MODELO_BASE / "config.json",
        MODELO_BASE / "model.safetensors",
    ]
    faltantes = [str(p) for p in necesarios if not p.is_file()]
    if faltantes:
        raise FileNotFoundError(
            "Faltan archivos. Ejecuta preparar_datos.py o descarga DistilBERT:\n"
            + "\n".join(faltantes)
        )
    if not torch.cuda.is_available():
        raise RuntimeError(
            "CUDA no esta disponible. Verifica tu instalacion de PyTorch con CUDA "
            "y el controlador NVIDIA (nvidia-smi)."
        )


def metricas(resultado):
    logits, etiquetas = resultado
    probabilidades = 1.0 / (1.0 + np.exp(-np.clip(logits, -40, 40)))
    predicciones = (probabilidades >= 0.5).astype(int)
    etiquetas = np.asarray(etiquetas).astype(int)
    return {
        "f1_micro": float(f1_score(etiquetas, predicciones, average="micro", zero_division=0)),
        "f1_macro": float(f1_score(etiquetas, predicciones, average="macro", zero_division=0)),
        "precision_micro": float(precision_score(etiquetas, predicciones, average="micro", zero_division=0)),
        "recall_micro": float(recall_score(etiquetas, predicciones, average="micro", zero_division=0)),
    }


def main():
    parser = argparse.ArgumentParser(description="Entrenamiento multietiqueta TransformerDS")
    modo = parser.add_mutually_exclusive_group(required=True)
    modo.add_argument("--prueba", action="store_true", help="Solo 3 pasos de entrenamiento")
    modo.add_argument("--completo", action="store_true", help="Entrenar y evaluar con todos los datos")
    args = parser.parse_args()

    comprobar_archivos()
    print("GPU:", torch.cuda.get_device_name(0))

    with (DATOS / "etiquetas.json").open(encoding="utf-8") as archivo:
        etiquetas = json.load(archivo)
    if len(etiquetas) != 9:
        raise ValueError("Se esperaban 9 etiquetas en etiquetas.json")

    tokenizer = AutoTokenizer.from_pretrained(str(MODELO_BASE), local_files_only=True)
    modelo = AutoModelForSequenceClassification.from_pretrained(
        str(MODELO_BASE),
        num_labels=len(etiquetas),
        problem_type="multi_label_classification",
        id2label={i: etiqueta for i, etiqueta in enumerate(etiquetas)},
        label2id={etiqueta: i for i, etiqueta in enumerate(etiquetas)},
        local_files_only=True,
    )

    archivos = {
        "train": str(DATOS / "train.jsonl"),
        "validation": str(DATOS / "validation.jsonl"),
        "test": str(DATOS / "test.jsonl"),
    }
    datos = load_dataset("json", data_files=archivos)

    if args.prueba:
        datos["train"] = datos["train"].select(range(min(128, len(datos["train"]))))
        datos["validation"] = datos["validation"].select(range(min(48, len(datos["validation"]))))

    def tokenizar(lote):
        return tokenizer(lote["text"], truncation=True, max_length=128)

    datos = datos.map(tokenizar, batched=True, remove_columns=["text"])

    def agrupar(ejemplos):
        entradas = [
            {clave: valor for clave, valor in ejemplo.items() if clave != "labels"}
            for ejemplo in ejemplos
        ]
        lote = tokenizer.pad(entradas, padding=True, return_tensors="pt")
        lote["labels"] = torch.tensor(
            [ejemplo["labels"] for ejemplo in ejemplos], dtype=torch.float32
        )
        return lote

    carpeta_salida = BASE / "salidas" / ("prueba" if args.prueba else "entrenamiento")
    opciones = dict(
        output_dir=str(carpeta_salida),
        per_device_train_batch_size=2,
        per_device_eval_batch_size=4,
        gradient_accumulation_steps=8,
        learning_rate=2e-5,
        fp16=True,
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
            num_train_epochs=2,
            eval_strategy="epoch",
            save_strategy="epoch",
            save_total_limit=2,
            load_best_model_at_end=True,
            metric_for_best_model="eval_f1_micro",
            greater_is_better=True,
            logging_steps=100,
            warmup_steps=50,
        )

    entrenador = Trainer(
        model=modelo,
        args=TrainingArguments(**opciones),
        train_dataset=datos["train"],
        eval_dataset=datos["validation"],
        data_collator=agrupar,
        processing_class=tokenizer,
        compute_metrics=None if args.prueba else metricas,
    )

    print("Iniciando", "PRUEBA (3 pasos)" if args.prueba else "ENTRENAMIENTO COMPLETO")
    entrenador.train()

    if args.prueba:
        print("PRUEBA FINALIZADA CORRECTAMENTE. Aun no se guardo un modelo entrenado.")
        return

    print("Evaluando con el conjunto de prueba (no usado para entrenar)...")
    resultados = entrenador.evaluate(eval_dataset=datos["test"], metric_key_prefix="test")
    MODELO_FINAL.mkdir(parents=True, exist_ok=True)
    entrenador.save_model(str(MODELO_FINAL))
    tokenizer.save_pretrained(str(MODELO_FINAL))
    with (MODELO_FINAL / "resultados_test.json").open("w", encoding="utf-8") as archivo:
        json.dump(resultados, archivo, ensure_ascii=False, indent=2)
    print("MODELO ENTRENADO GUARDADO EN:", MODELO_FINAL)
    print("F1 micro en test:", resultados.get("test_f1_micro"))


if __name__ == "__main__":
    main()
