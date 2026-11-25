
import json
from pathlib import Path
from datasets import load_dataset, ClassLabel
from huggingface_hub import hf_hub_download

print("Cargando MASSIVE en español...")

# Descargar los datos oficiales de MASSIVE.
repositorio = "AmazonScience/massive"
version = "652cfbfc9b0c5bc87b7e8213127601725b2e6be5"

archivos = {}

for division in ["train", "validation", "test"]:
    print(f"Descargando {division}...")

    archivos[division] = hf_hub_download(
        repo_id=repositorio,
        repo_type="dataset",
        filename=f"es-ES/massive-{division}.parquet",
        revision=version
    )

# Cargar los archivos descargados.
datos = load_dataset(
    "parquet",
    data_files=archivos
)

print("Dataset cargado correctamente.")

# IDs originales de las intenciones que utilizaremos.
nombres_originales = {
    1: "iot_hue_lightchange",
    7: "music_dislikeness",
    8: "iot_wemo_off",
    13: "weather_query",
    18: "iot_hue_lightup",
    23: "alarm_query",
    24: "iot_wemo_on",
    28: "music_settings",
    31: "iot_hue_lightdim",
    34: "iot_cleaning",
    40: "iot_hue_lightoff",
    41: "iot_hue_lighton",
    43: "music_likeness",
    45: "play_music",
    48: "alarm_set",
    52: "alarm_remove",
    56: "iot_coffee",
    57: "music_query"
}

campo_intencion = datos["train"].features["intent"]

# Convertir cada etiqueta a su nombre.
def nombre_intencion(valor):
    if isinstance(campo_intencion, ClassLabel):
        return campo_intencion.int2str(int(valor))

    if isinstance(valor, str) and not valor.isdigit():
        return valor

    return nombres_originales.get(int(valor), "")


# Seleccionar las categorías de nuestro asistente.
def permitir_intencion(nombre):
    return (
        nombre.startswith("music_")
        or nombre.startswith("weather_")
        or nombre.startswith("alarm_")
        or nombre.startswith("iot_")
        or nombre == "play_music"
    )


# Obtener las intenciones seleccionadas.
intenciones = sorted({
    nombre_intencion(ejemplo["intent"])
    for division in ["train", "validation", "test"]
    for ejemplo in datos[division]
    if permitir_intencion(
        nombre_intencion(ejemplo["intent"])
    )
})

if not intenciones:
    raise ValueError(
        "No se encontraron intenciones válidas."
    )

# Crear los nuevos identificadores.
ids = {
    nombre: indice
    for indice, nombre in enumerate(intenciones)
}

# Crear la carpeta de salida.
carpeta = (
    Path(__file__).resolve().parent
    / "data"
    / "massive-es"
)

carpeta.mkdir(parents=True, exist_ok=True)

# Preparar los archivos JSONL.
for division in ["train", "validation", "test"]:
    archivo = carpeta / f"{division}.jsonl"
    cantidad = 0

    with archivo.open("w", encoding="utf-8") as f:
        for ejemplo in datos[division]:
            nombre = nombre_intencion(
                ejemplo["intent"]
            )

            if nombre not in ids:
                continue

            texto = ejemplo["utt"].strip()

            if not texto:
                continue

            registro = {
                "text": texto,
                "labels": ids[nombre]
            }

            f.write(
                json.dumps(
                    registro,
                    ensure_ascii=False
                ) + "\n"
            )

            cantidad += 1

    print(f"{division}: {cantidad} ejemplos")

# Guardar los nombres de las etiquetas.
with (carpeta / "etiquetas.json").open(
    "w", encoding="utf-8"
) as f:
    json.dump(
        intenciones,
        f,
        ensure_ascii=False,
        indent=2
    )

print(f"Intenciones seleccionadas: {len(intenciones)}")
print("DATOS MASSIVE PREPARADOS CORRECTAMENTE")
