
import json
from pathlib import Path
from datasets import load_dataset

print("Cargando GoEmotions...")

datos = load_dataset(
    "google-research-datasets/go_emotions",
    "simplified"
)

emociones = [
    "admiration",
    "amusement",
    "anger",
    "fear",
    "gratitude",
    "joy",
    "sadness",
    "surprise",
    "neutral"
]

etiquetas_originales = (
    datos["train"].features["labels"].feature.names
)

ids = [
    etiquetas_originales.index(nombre)
    for nombre in emociones
]

ids_permitidos = set(ids)

carpeta = Path("data/goemotions-9")
carpeta.mkdir(parents=True, exist_ok=True)

for division in ["train", "validation", "test"]:
    archivo = carpeta / f"{division}.jsonl"
    cantidad = 0

    with archivo.open("w", encoding="utf-8") as f:
        for ejemplo in datos[division]:
            originales = set(ejemplo["labels"])

            # Conservar ejemplos con etiquetas
            # exclusivamente de las 9 categorias.
            if not originales:
                continue

            if not originales.issubset(ids_permitidos):
                continue

            vector = [
                int(id_emocion in originales)
                for id_emocion in ids
            ]

            registro = {
                "text": ejemplo["text"],
                "labels": vector
            }

            f.write(
                json.dumps(
                    registro,
                    ensure_ascii=False
                ) + "\n"
            )
            cantidad += 1

    print(f"{division}: {cantidad} ejemplos")

with (carpeta / "etiquetas.json").open(
    "w", encoding="utf-8"
) as f:
    json.dump(
        emociones,
        f,
        ensure_ascii=False,
        indent=2
    )

print("DATOS PREPARADOS CORRECTAMENTE")
