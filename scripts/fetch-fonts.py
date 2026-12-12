"""Download the unchanged, OFL-licensed font files from Google Fonts."""
import urllib.request
from pathlib import Path

root = Path(__file__).resolve().parents[1]
for filename in ["BeVietnamPro-Regular.ttf", "BeVietnamPro-Bold.ttf", "OFL.txt"]:
    url = "https://raw.githubusercontent.com/google/fonts/main/ofl/bevietnampro/" + filename
    destination = root / ("core/ui/src/main/res/font/" + filename.replace("BeVietnamPro-Regular.ttf", "be_vietnam_pro_regular.ttf").replace("BeVietnamPro-Bold.ttf", "be_vietnam_pro_bold.ttf") if filename != "OFL.txt" else "licenses/BeVietnamPro-OFL.txt")
    destination.parent.mkdir(parents=True, exist_ok=True)
    with urllib.request.urlopen(url, timeout=45) as response:
        destination.write_bytes(response.read())
    print(destination.relative_to(root), destination.stat().st_size)
