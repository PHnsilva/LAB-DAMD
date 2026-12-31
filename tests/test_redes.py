import os
import socket
import subprocess
import sys
import threading
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


class ComunicacaoRedesTest(unittest.TestCase):
    def _executar_protocolo(self, protocolo, tipo):
        with socket.socket(socket.AF_INET, tipo) as reserva:
            reserva.bind(("127.0.0.1", 0))
            porta = reserva.getsockname()[1]

        ambiente = os.environ.copy()
        ambiente.update({
            "LAB_HOST": "127.0.0.1",
            "LAB_BIND_HOST": "127.0.0.1",
            f"LAB_{protocolo.upper()}_PORT": str(porta),
            "PYTHONUTF8": "1",
            "PYTHONUNBUFFERED": "1",
        })
        pasta = ROOT / "lab-redes" / "python" / protocolo
        servidor = subprocess.Popen(
            [sys.executable, str(pasta / f"servidor_{protocolo}.py")],
            env=ambiente, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, encoding="utf-8",
        )
        pronto = threading.Event()

        def ler_saida():
            for linha in servidor.stdout:
                if "Servidor aguardando" in linha:
                    pronto.set()

        leitor = threading.Thread(target=ler_saida, daemon=True)
        leitor.start()
        try:
            self.assertTrue(pronto.wait(10), "O servidor não iniciou a tempo.")
            cliente = subprocess.run(
                [sys.executable, str(pasta / f"cliente_{protocolo}.py")],
                input="teste\nsair\n", capture_output=True, text=True,
                encoding="utf-8", env=ambiente, timeout=10,
            )
            self.assertEqual(cliente.returncode, 0, cliente.stderr)
            self.assertIn("Monitor responde", cliente.stdout)
            self.assertIn("teste", cliente.stdout)
        finally:
            servidor.terminate()
            try:
                servidor.wait(timeout=5)
            except subprocess.TimeoutExpired:
                servidor.kill()
                servidor.wait()
            leitor.join(timeout=5)
            servidor.stdout.close()

    def test_tcp(self):
        self._executar_protocolo("tcp", socket.SOCK_STREAM)

    def test_udp(self):
        self._executar_protocolo("udp", socket.SOCK_DGRAM)


if __name__ == "__main__":
    unittest.main()
