"""Resume o statistics.json do relatório do JMeter e falha se a taxa de erros passar do limite.

Uso: python3 conferir_carga.py caminho/statistics.json
O limite vem da variável de ambiente LIMITE_ERROS (em %, padrão 1).
"""
import json
import os
import sys


def main(caminho):
    total = json.load(open(caminho, encoding="utf-8"))["Total"]
    limite = float(os.environ.get("LIMITE_ERROS", "1"))
    erros = total["errorPct"]

    linhas = [
        "| Requisições | Erros (%) | Média (ms) | P90 (ms) | P95 (ms) | P99 (ms) | Vazão (req/s) |",
        "|---|---|---|---|---|---|---|",
        "| {} | {:.2f} | {:.0f} | {:.0f} | {:.0f} | {:.0f} | {:.2f} |".format(
            total["sampleCount"], erros, total["meanResTime"], total["pct1ResTime"],
            total["pct2ResTime"], total["pct3ResTime"], total["throughput"]),
    ]
    print("\n".join(linhas))
    resumo = os.environ.get("GITHUB_STEP_SUMMARY")
    if resumo:
        with open(resumo, "a", encoding="utf-8") as saida:
            saida.write("## Carga no BlazeDemo\n\n" + "\n".join(linhas) + "\n")

    if erros > limite:
        print("::error::Taxa de erros de {:.2f}% acima do limite de {}%".format(erros, limite))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
