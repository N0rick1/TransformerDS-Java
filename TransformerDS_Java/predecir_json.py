
import json
import sys
from pathlib import Path

# Carpeta donde se guardara el modelo MASSIVE.
BASE = Path(__file__).resolve().parent
MODELO = BASE / "modelo" / "distilbert-massive-es"


def predecir_simulacion(texto):
    # Ejemplo para comprobar la conexion Java-Python.
    # No representa una prediccion real.
    if texto.lower().strip() == "pon una alarma a las siete":
        intencion = "alarm_set"
    else:
        intencion = "sin_prediccion"

    return {
        "texto": texto,
        "modo": "simulacion",
        "intencion": intencion,
        "confianza": None,
        "mensaje": "Resultado de prueba, sin modelo entrenado"
    }


def predecir_real(texto):
    import torch
    from transformers import (
        AutoTokenizer,
        AutoModelForSequenceClassification
    )

    # Cargar el modelo entrenado.
    tokenizer = AutoTokenizer.from_pretrained(
        str(MODELO),
        local_files_only=True
    )

    modelo = AutoModelForSequenceClassification.from_pretrained(
        str(MODELO),
        local_files_only=True
    )

    modelo.eval()

    # Preparar el texto.
    entradas = tokenizer(
        texto,
        return_tensors="pt",
        truncation=True,
        max_length=128
    )

    # Obtener la prediccion.
    with torch.inference_mode():
        salida = modelo(**entradas)

        probabilidades = torch.softmax(
            salida.logits,
            dim=-1
        )[0]

    indice = int(torch.argmax(probabilidades).item())

    intencion = modelo.config.id2label[indice]
    confianza = float(probabilidades[indice].item())

    return {
        "texto": texto,
        "modo": "real",
        "intencion": intencion,
        "confianza": round(confianza, 4)
    }


def main():
    if len(sys.argv) < 2:
        print(
            "Error: falta el texto",
            file=sys.stderr
        )
        sys.exit(1)

    texto = " ".join(sys.argv[1:]).strip()

    if not texto:
        print(
            "Error: el texto esta vacio",
            file=sys.stderr
        )
        sys.exit(1)

    # Utilizar el modelo real cuando este disponible.
    try:
        if (MODELO / "config.json").is_file():
            resultado = predecir_real(texto)
        else:
            resultado = predecir_simulacion(texto)

        print(
            json.dumps(
                resultado,
                ensure_ascii=False
            )
        )

    except Exception as error:
        print(
            f"Error al realizar la prediccion: {error}",
            file=sys.stderr
        )
        sys.exit(1)


if __name__ == "__main__":
    main()
