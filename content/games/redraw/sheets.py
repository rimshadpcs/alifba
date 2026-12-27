import json,os
R='/Users/rimshad/AndroidStudioProjects/Alifba/content/games/memory-'; P=os.getcwd()
CSS='<style>*{box-sizing:border-box}body{margin:0;background:#FFF8EA;font-family:"Avenir Next",sans-serif;color:#3B2F2A;padding:30px 36px}h1{font-size:34px;margin:0 0 4px}h2{font-size:22px;margin:18px 0 8px;color:#8A6A4A}.r{display:flex;gap:14px}.r img{display:block}.c{width:150px;text-align:center;font-size:17px;font-weight:600}.c img{width:150px;height:150px;margin-bottom:4px}.b img{width:140px}</style>'
SZ=[]
for i,(g,t) in enumerate((('masjid','Masjid treasures'),('hajj','Hajj journey'),('zoo','Quran zoo'),('water','Wonders of water'),('ramadan','Ramadan nights'))):
    d=json.load(open(f'{R}{g}/memory-{g}.json')); h=f'<meta charset=utf8>{CSS}<h1>Memory: {t}</h1>'
    for lab,b in (('Now','now'),('New','new/art')):
        h+=f'<h2>{lab}</h2><div class=r><div class=b><img src="{P}/{b}/{g}/{d["cardBack"]}.webp" width=250 style="width:250px"></div><div style="display:grid;grid-template-columns:repeat(5,150px);gap:10px 14px">'+''.join(f'<div class=c><img src="{P}/{b}/{g}/{p["art"]}.webp">{p["name"]}</div>' for p in d['pairs'])+'</div></div>'
    open(f's{i}.html','w').write(h); SZ.append(f's{i}.html,/Users/rimshad/Documents/iosApp/art-review/{58+i}-play-memory-{g}.png,1150,950')
# the name card, and the cards at the size they have on a phone (a mock-up)
def nm(b): return f'<div style="position:relative;width:480px;height:192px;border-radius:22px;overflow:hidden"><img src="{P}/{b}/match/name_card_bg.webp" width=480 height=192><div style="position:absolute;left:28px;top:70px;font-size:40px;font-weight:700">Yunus</div></div>'
h=f'<meta charset=utf8>{CSS}<h1>Match the prophets: name card</h1><div class=r style="margin-top:12px"><div><h2>Now</h2>{nm("now")}</div><div><h2>New</h2>{nm("new/art")}</div></div><h1 style="margin-top:34px">Mock-up: cards at phone size</h1>'
for g in ('masjid','hajj','zoo','water','ramadan'):
    d=json.load(open(f'{R}{g}/memory-{g}.json')); h+='<div class=r style="gap:6px;margin-top:12px">'
    for k in range(12):
        if k in (3,8): h+=f'<div style="width:84px;height:112px;border-radius:12px;overflow:hidden"><img src="{P}/new/art/{g}/{d["cardBack"]}.webp" width=84 height=112></div>'
        else:
            p=d['pairs'][k-(k>3)-(k>8)]; h+=f'<div style="width:84px;height:112px;border-radius:12px;background:#fff;padding:5px;text-align:center;font-size:12px;font-weight:700;line-height:14px;box-shadow:0 1px 3px #0002"><img src="{P}/new/art/{g}/{p["art"]}.webp" width=74 height=74 style="margin-bottom:3px">{p["name"]}</div>'
    h+='</div>'
open('s5.html','w').write(h); SZ.append('s5.html,/Users/rimshad/Documents/iosApp/art-review/63-play-name-card-and-phone-size.png,1150,1040')
open('sz','w').write(' '.join(SZ))
