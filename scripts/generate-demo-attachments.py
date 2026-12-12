"""Generate small, original offline fixtures; never include these in live assets.

Requires Pillow, reportlab and imageio-ffmpeg. These are development tools only.
"""

import math
import struct
import subprocess
import wave
from pathlib import Path

from PIL import Image, ImageDraw
from reportlab.pdfgen import canvas
import imageio_ffmpeg


def main():
    output = Path(__file__).resolve().parents[1] / "app/src/demo/assets/attachments"
    output.mkdir(parents=True, exist_ok=True)
    image = Image.new("RGB", (640, 400), "#202B2C")
    drawing = ImageDraw.Draw(image)
    drawing.ellipse((390, 45, 500, 155), fill="#ECA88F")
    drawing.polygon([(0, 400), (200, 150), (440, 400)], fill="#54624D")
    drawing.polygon([(220, 400), (440, 200), (640, 400)], fill="#B84630")
    drawing.text((30, 30), "HOP NHAT / OFFLINE SAMPLE", fill="#FFFDF8")
    image.save(output / "hopnhat-sample.jpg", quality=85)
    with wave.open(str(output / "hopnhat-sample.wav"), "wb") as audio:
        audio.setparams((1, 2, 16000, 0, "NONE", "not compressed"))
        audio.writeframes(b"".join(struct.pack("<h", int(2500 * math.sin(2 * math.pi * 440 * t / 16000))) for t in range(32000)))
    document = canvas.Canvas(str(output / "hopnhat-sample.pdf"), invariant=1)
    document.setTitle("Hop Nhat offline sample")
    document.drawString(60, 780, "HOP NHAT / OFFLINE SAMPLE")
    document.drawString(60, 750, "This document is a demo attachment, not a real conversation.")
    document.save()
    subprocess.run([
        imageio_ffmpeg.get_ffmpeg_exe(), "-y", "-loop", "1", "-i", str(output / "hopnhat-sample.jpg"),
        "-t", "2", "-r", "12", "-an", "-c:v", "libx264", "-pix_fmt", "yuv420p",
        "-movflags", "+faststart", str(output / "hopnhat-sample.mp4"),
    ], check=True, capture_output=True)
    for file in sorted(output.iterdir()):
        print(file.name, file.stat().st_size)


if __name__ == "__main__":
    main()
