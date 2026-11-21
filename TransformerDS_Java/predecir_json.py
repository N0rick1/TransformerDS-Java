
import json
import sys

def predecir_emociones(texto):
    # Respuesta simulada para probar
    # la comunicacion entre Java y Python.
    return {
        "texto": texto,
        "modo": "simulacion",
        "emociones": [
            {
                "nombre": "neutral",
                "probabilidad": 0.0
            }
        ]
    }

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Error: falta el texto", file=sys.stderr)
        sys.exit(1)

    texto = " ".join(sys.argv[1:])

    resultado = predecir_emociones(texto)

    print(json.dumps(resultado, ensure_ascii=False))
