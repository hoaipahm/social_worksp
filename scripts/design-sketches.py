"""Write development-only first-viewport sketches for the native UI direction decision."""
import base64
from pathlib import Path

root = Path(__file__).resolve().parents[1]
directory = root / ".impeccable/mocks/decision"
directory.mkdir(parents=True, exist_ok=True)
font = base64.b64encode((root / "core/ui/src/main/res/font/be_vietnam_pro_regular.ttf").read_bytes()).decode()
for name, background, surface, ink, accent, radius in [
    ("rhythm", "#F5F1E8", "#FFFDF8", "#202B2C", "#B84630", "16px"),
    ("editorial", "#FAF9F6", "#FFFFFF", "#192C34", "#B84630", "0px"),
    ("ink", "#EEE7D8", "#FEFBF3", "#252723", "#A33E2C", "8px"),
]:
    style = f"""@font-face{{font-family:Vietnam;src:url(data:font/ttf;base64,{font})}}*{{box-sizing:border-box}}body{{margin:0;width:390px;height:844px;overflow:hidden;background:{background};color:{ink};font:13px Vietnam,sans-serif}}header{{padding:27px 22px 16px}}h1{{font-size:31px;letter-spacing:-1.1px;margin:0 0 6px;line-height:1.3}}.head{{display:flex;align-items:center;justify-content:space-between}}.tools{{display:flex;gap:12px}}.tool{{width:36px;height:36px;border:1px solid #d3d0c7;border-radius:12px;display:grid;place-items:center}}.meta{{font-size:11px;color:#64685f;display:flex;gap:8px;align-items:center}}.dot{{width:6px;height:6px;border-radius:50%;background:{accent}}}.tabs{{display:flex;border-bottom:1px solid #d4d1c8;margin:0 22px 18px;gap:28px;height:42px}}.tabs b{{font-size:12px;border-bottom:3px solid {accent};padding-top:9px}}.tabs span{{font-size:12px;padding-top:9px;color:#62685f}}main{{padding:0 14px}}.group{{background:{surface};border-radius:{radius};margin-bottom:13px;overflow:hidden}}.grouphead{{height:55px;display:flex;align-items:center;gap:10px;padding:0 14px;border-bottom:1px solid #e5e0d5}}.badge{{width:27px;height:27px;display:grid;place-items:center;border-radius:8px;color:white;font-size:10px;font-weight:bold}}.grow{{flex:1}}.count{{font-size:11px;color:#73786d}}.headname{{font-weight:bold;font-size:14px}}.unread{{background:{ink};color:{surface};padding:3px 6px;border-radius:6px;font-size:10px}}.row{{height:74px;display:flex;gap:12px;padding:13px 14px;align-items:center}}.avatar{{width:42px;height:42px;border-radius:13px;display:grid;place-items:center;font-size:12px;font-weight:bold;flex-shrink:0}}.who{{display:flex;justify-content:space-between;align-items:center;margin-bottom:6px}}.who strong{{font-size:13px}}.who time{{font-size:10px;color:#73786d}}.preview{{font-size:11px;color:#59635e;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:240px}}.previewline{{display:flex;gap:8px;align-items:center}}.hint{{font-size:9px;color:#74776d;padding:6px;text-align:center;background:rgba(90,80,55,.035)}}.collapsed{{height:57px;border-bottom:0}}nav{{position:absolute;bottom:0;left:0;width:390px;height:78px;background:{surface};border-top:1px solid #dedbd0;display:flex;justify-content:space-evenly;align-items:center}}.navitem{{display:grid;gap:5px;justify-items:center;color:#71786f;font-size:10px;width:75px}}.activeicon{{background:{ink};color:{surface};width:48px;height:30px;display:grid;place-items:center;border-radius:10px}}svg{{width:20px;height:20px;fill:none;stroke:currentColor;stroke-width:1.7;stroke-linecap:round;stroke-linejoin:round}}"""
    rows = [
        ("ND", "Android Developers", "Alex: has anyone tried the new TDLib?", "09:26", "12", "#E0EAE9"),
        ("MA", "Minh Anh", "Meet at our usual place at 7 tonight", "09:12", "1", "#F4E3D7"),
    ]
    def row(initials, title, preview, time, unread, color):
        return f'<div class="row"><div class="avatar" style="background:{color}">{initials}</div><div class="grow"><div class="who"><strong>{title}</strong><time>{time}</time></div><div class="previewline"><div class="preview grow">{preview}</div><span class="unread">{unread}</span></div></div></div>'
    def group(label, short, color, count, unread, content, expanded=True):
        return f'<section class="group"><div class="grouphead {"" if expanded else "collapsed"}"><span class="badge" style="background:{color}">{short}</span><div class="grow"><div class="headname">{label}</div><span class="count">{count} conversations</span></div><span class="unread">{unread}</span><span>{"⌄" if expanded else "›"}</span></div>{content}</section>'
    icon = lambda path: f'<svg viewBox="0 0 24 24"><path d="{path}"/></svg>'
    search = icon('M21 21l-5-5M18 10a8 8 0 1 1-16 0a8 8 0 1 1 16 0')
    settings = icon('M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8M12 3v2M12 19v2M3 12h2M19 12h2M5 5l2 2M17 17l2 2M5 19l2-2M17 7l2-2')
    groups = group('Telegram','TG','#1A78AB',6,14,''.join(row(*r) for r in rows)+'<div class="hint">Scroll to see all 6 conversations</div>')
    groups += group('Zalo','Z','#0B5BD3',4,7,row('M','Mom','Had breakfast? Remember your jacket','09:20','2','#E7EAD8')+row('L','Class 12A3','Sam: who is coming to the reunion?','08:55','5','#ECE1D5')+'<div class="hint">Scroll to see all 4 conversations</div>')
    groups += group('WhatsApp','WA','#0F7A41',2,1,'',False)
    groups += group('Messenger','MS','#7A3FE0',2,3,'',False)
    navicons=[('Inbox','M3 4h18v16H3zM3 13h5l2 3h4l2-3h5'),('Tasks','M21 11v1a9 9 0 1 1-5-8M21 4l-9 10-3-3'),('Search','M21 21l-5-5M18 10a8 8 0 1 1-16 0a8 8 0 1 1 16 0'),('Connections','M8 2v5M16 2v5M6 7h12v4a6 6 0 0 1-12 0zM12 17v5')]
    nav=''.join(f'<div class="navitem"><div class="{"activeicon" if i==0 else ""}">{icon(path)}</div>{label}</div>' for i,(label,path) in enumerate(navicons))
    html=f'<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><style>{style}</style><header><div class="head"><h1>Hop Nhat</h1><div class="tools"><span class="tool">{search}</span><span class="tool">{settings}</span></div></div><div class="meta"><i class="dot"></i>27 unread<span>·</span>Sample data</div></header><div class="tabs"><b>By platform</b><span>Timeline</span></div><main>{groups}</main><nav>{nav}</nav></html>'
    (directory / f'{name}.html').write_text(html,encoding='utf-8')
print('Wrote 3 native-screen composition sketches; these are design options, not Android runtime evidence.')
