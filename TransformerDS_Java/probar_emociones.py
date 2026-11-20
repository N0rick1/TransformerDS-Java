"""Probar el clasificador multietiqueta DistilBERT entrenado con GoEmotions.

Guarda este archivo en D:\\TransformerDS_Java y ejecuta:
    .\\.venv\\Scripts\\python.exe probar_emociones.py
"""

from pathlib import Path

import torch
from transformers import AutoModelForSequenceClassification, AutoTokenizer


BASE = Path(__file__).resolve().parent
CARPETA_MODELO = BASE / "modelo" / "distilbert-emociones"
UMBRAL = 0.5


def main():
    if not (CARPETA_MODELO / "config.json").is_file():
        print("No se encontro el modelo entrenado en:")
        print(CARPETA_MODELO)
        return

    dispositivo = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print("Cargando modelo de emociones...")
    tokenizador = AutoTokenizer.from_pretrained(str(CARPETA_MODELO), local_files_only=True)
    modelo = AutoModelForSequenceClassification.from_pretrained(
        str(CARPETA_MODELO), local_files_only=True
    ).to(dispositivo)
    modelo.eval()
    print("Modelo listo. Dispositivo:", dispositivo)
    print("Escribe un texto en ingles para probarlo; pulsa Enter sin texto para salir.")

    while True:
        texto = input("\nTexto: ").strip()
        if not texto:
            break

        entradas = tokenizador(
            texto, return_tensors="pt", truncation=True, max_length=128
        )
        entradas = {clave: valor.to(dispositivo) for clave, valor in entradas.items()}

        with torch.inference_mode():
            probabilidades = torch.sigmoid(modelo(**entradas).logits)[0].cpu().tolist()

        resultados = sorted(
            ((modelo.config.id2label[i], prob) for i, prob in enumerate(probabilidades)),
            key=lambda elemento: elemento[1],
            reverse=True,
        )
        print("Puntuaciones por emocion:")
        for nombre, prob in resultados:
            marca = " [DETECTADA]" if prob >= UMBRAL else ""
            print(f"  {nombre:<12} {prob * 100:5.1f}%{marca}")

        if not any(prob >= UMBRAL for _, prob in resultados):
            print("Ninguna emocion supero el umbral de 50%.")

    print("Fin de la prueba.")


if __name__ == "__main__":
    main()
