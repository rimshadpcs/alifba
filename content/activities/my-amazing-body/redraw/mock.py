# phone-size mock-ups from the app's own numbers (BodyGeo, BodyScreen, BodyInteractions)
import math,os
w,u=1560,720; rh=720; rw=1280; rx=140
P='file://'+os.getcwd()+'/'
bw,bh=.39*rh,.78*rh; bx,by=rx+.5*rw-bw/2,.95*rh-bh
def im(src,n,cx,cy,W,H,o=1,rot=0,d='art'): return f'<img src="{P}{src}/{d}/{n}.webp" style="position:absolute;left:{cx-W/2}px;top:{cy-H/2}px;width:{W}px;height:{H}px;object-fit:contain;opacity:{o};transform:rotate({rot}deg)">'
def kid(src,k,t,x=bx,y=by,W=bw,blink=0,tr=''):
    H=2*W; m=f'{P}{src}/art/char_{k}_skin.webp'
    s=f'<div style="position:absolute;inset:0;isolation:isolate"><img src="{m}" style="position:absolute;width:100%;height:100%"><div style="position:absolute;inset:0;background:{t};mix-blend-mode:multiply;-webkit-mask:url({m}) 0 0/100% 100%"></div></div><img src="{P}{src}/art/char_{k}.webp" style="position:absolute;width:100%;height:100%">'
    if blink: s+=''.join(f'<div style="position:absolute;left:{q*W-.015*H/.78}px;top:{.165*H-.01*H/.78}px;width:{.03*H/.78}px;height:{.02*H/.78}px;border-radius:50%;background:{t}"></div>' for q in (.44,.56))
    return f'<div style="position:absolute;left:{x}px;top:{y}px;width:{W}px;height:{H}px;transform-origin:50% 100%;{tr}">{s}</div>'
def fr(src,s,veil=0,kd=None,night=0): return f'<div style="position:relative;width:{w}px;height:{u}px;overflow:hidden;background:linear-gradient(#FCE9EC 80%,#F6D3DA 80%)"><img src="{P}{src}/scenes/room.webp" style="position:absolute;left:{rx}px;width:{rw}px;height:{rh}px">{kd or ""}<div style="position:absolute;inset:0;background:#2A1F3D;opacity:{veil}"></div>{s}</div>'
sp=dict(cl=(.58,.36),ch=(.44,.40),hand=(.14,.56),eyes=(.5,.165),ears=(.3,.18),head=(.5,.06),leg=(.42,.8),tum=(.5,.5))
box=lambda p:(bx+p[0]*bw,by+p[1]*bh)
def marks(src,found=('cl','leg')): return ''.join(im(src,'star_gold' if k in found else 'marker',*box(p),(.05 if k in found else .07)*rh,(.05 if k in found else .07)*rh) for k,p in sp.items())
T=('#F1C29B','#B5784A')
home=lambda s,k,t: fr(s,marks(s),0,kid(s,k,t))
def bubble(s,n,sz,p,k,t):
    x,y=box(p); y=max(y,.33*rh); d=.62*rh
    return fr(s,f'<div style="position:absolute;left:{x-d/2}px;top:{y-d/2}px;width:{d}px;height:{d}px;border-radius:50%;background:#1E3358d9"></div>'+im(s,n,x,y,sz*rh,sz*rh)+im(s,'xray_bubble',x,y,d,d),.35,kid(s,k,t))
def xray(s,k,t,c=(.5,.36)):
    x,y=box(c); r=.14*rh
    return fr(s,f'<div style="position:absolute;inset:0;clip-path:circle({r}px at {x}px {y}px)"><div style="position:absolute;inset:0;background:#1E3358d9"></div><img src="{P}{s}/art/skeleton_2.webp" style="position:absolute;left:{bx}px;top:{by}px;width:{bw}px;height:{bh}px"></div>'+im(s,'xray_glass',x,y,.34*rh,.34*rh),0,kid(s,k,t))
def colours(s): return f'<div style="position:relative;width:{w}px;height:{u}px;overflow:hidden;background:#2A1F3D"><img src="{P}{s}/art/colour_scene.webp" style="position:absolute;left:{rx}px;width:{rw}px;height:{rh}px">'+''.join(f'<div style="position:absolute;left:{rx+x*rw-.09*rh}px;top:{y*rh-.09*rh}px;width:{.18*rh-8}px;height:{.18*rh-8}px;border:4px solid #fff;border-radius:50%"></div>' for x,y in ((.16,.62),(.32,.36),(.72,.56),(.42,.78)))+'</div>'
def mem(s):
    ty=.71*rh; o=f'<div style="position:absolute;left:{.15*w}px;top:{ty-5}px;width:{.7*w}px;height:11px;border-radius:6px;background:#B07A4A"></div>'
    for x,n,up in ((.28,'apple',.22),(.5,'key',0),(.72,'ball',0)): o+=im(s,'memory_'+n,x*w,.62*rh,.18*rh,.18*rh)+im(s,'cup',x*w,ty-.12*rh-up*rh,.24*rh,.24*rh)
    return fr(s,o,.35,kid(s,'boy',T[0]))
def plate(s):
    c=w/2; o=im(s,'plate',c,.5*rh,.6*rh,.6*rh); X=lambda k:c-.3*rh+(k+.5)*.2*rh
    o+=im(s,'food_dates',X(0),.5*rh-.075*rh,.14*rh,.14*rh)+im(s,'food_bread',X(0),.5*rh+.075*rh,.14*rh,.14*rh)+im(s,'food_water',X(1),.5*rh,.14*rh,.14*rh)+im(s,'food_fruit',c+.1*rh,.93*rh,.14*rh,.14*rh)
    return fr(s,o,.35,kid(s,'girl',T[1]))
def bedt(s,k,t):
    by2=.95*rh; o=f'<img src="{P}{s}/art/bed_2.webp" style="position:absolute;left:{w/2-rh/2}px;top:{by2-.5*rh}px;width:{rh}px;height:{.5*rh}px">'+kid(s,k,t,blink=1,tr=f'transform:translate({.332*rh}px,{-.25*rh}px) rotate(-90deg)')+f'<img src="{P}{s}/art/bed_blanket_2.webp" style="position:absolute;left:{w/2-rh/2}px;top:{by2-.5*rh}px;width:{rh}px;height:{.5*rh}px">'
    return fr(s,f'<div style="position:absolute;inset:0;background:#0E1A3A;opacity:.45"></div>'+im(s,'moon',.8*w,.15*rh,.16*rh,.16*rh),0,o)
def sound(s): return fr(s,im(s,'sound_bird',.2*w,.45*rh,.3*rh,.3*rh)+im(s,'sound_bell',.8*w,.45*rh,.3*rh,.3*rh),.35,kid(s,'girl',T[0]))
def pad(s):
    x,y=w/2,u/2; return fr(s,im(s,'fingerprint_pad',x,y,.36*rh,.36*rh)+f'<svg style="position:absolute;inset:0" width="{w}" height="{u}">'+''.join(f'<ellipse cx="{x}" cy="{y}" rx="{(.012+.0106*k)*rh*.8}" ry="{(.012+.0106*k)*rh*.96}" fill="none" stroke="#7A2E3B" stroke-width="2"/>' for k in range(12))+'</svg>',.35,kid(s,'boy',T[1]))
lab=lambda t: f'<div style="font:700 44px Helvetica;color:#1F2A44;padding:10px 4px 0">{t}</div>'
def page(fn,items): open(fn,'w').write('<body style="margin:0;background:#fff"><div style="display:grid;grid-template-columns:1560px 1560px;gap:16px;zoom:.5">'+''.join(items)+'</div>')
page('s1.html',[lab('Now'),lab('New')]+[x for q in (lambda s:home(s,'boy',T[0]),lambda s:home(s,'girl',T[1]),lambda s:xray(s,'boy',T[0]),lambda s:bedt(s,'girl',T[0])) for x in (q('now'),q('new'))])
page('s4.html',[lab('The heart that never rests'),lab('Breathing in and out'),bubble('new','heart',.3,sp['cl'],'boy',T[1]),bubble('new','lungs',.34,(.5,.38),'girl',T[0]),lab('Find the colours'),lab('Fingerprints'),colours('new'),pad('new'),lab('Remember what is hidden'),lab('Where is the sound?'),mem('new'),sound('new'),lab('The Sunnah plate'),lab('Bedtime'),plate('new'),bedt('new','boy',T[1])])
# all the pieces, now and new
N=(('heart','Heart'),('lungs','Lungs'),('fingerprint_pad','Fingerprint pad'),('xray_glass','X-ray glass'),('memory_apple','Apple'),('memory_key','Key'),('memory_ball','Ball'),('cup','Cup'),('food_dates','Dates'),('food_bread','Bread'),('food_fruit','Fruit'),('food_water','Water'),('sound_bird','Bird'),('sound_bell','Bell'),('sound_drum','Drum'),('plate','Plate'),('marker','Marker'),('star_gold','Found star'),('moon','Moon'),('xray_bubble','X-ray bubble'))
c=lambda src,n,W=150,H=150: f'<div style="width:{W}px;height:{H}px;background:{"#4C4468" if n in ("moon","marker","star_gold","xray_bubble","skeleton_2") else "#F3E9EE"};border-radius:14px;display:flex;align-items:center;justify-content:center"><img src="{P}{src}/art/{n}.webp" style="max-width:{W-12}px;max-height:{H-12}px"></div>'
h=''.join(f'<div><div style="font:700 19px Helvetica;margin:0 0 6px">{t}</div><div style="display:flex;gap:8px">{c("now",n)}{c("new",n)}</div></div>' for n,t in N)
b=''.join(f'<div><div style="font:700 19px Helvetica;margin:0 0 6px">{t}</div><div style="display:flex;gap:8px">{a}</div></div>' for t,a in (('Colour scene',''.join(f'<img src="{P}{s}/art/colour_scene.webp" style="width:648px;border-radius:14px">' for s in ('now','new'))),('Bed and blanket',''.join(f'<div style="position:relative;width:648px;height:330px;background:#F3E9EE;border-radius:14px">'+''.join(f'<img src="{P}{s}/art/{n}.webp" style="position:absolute;left:14px;top:10px;width:620px">' for n in ('bed_2','bed_blanket_2'))+'</div>' for s in ('now','new')))))
open('s3.html','w').write('<body style="margin:0;background:#fff;color:#1F2A44"><div style="padding:18px;width:1304px"><div style="font:700 24px Helvetica;margin-bottom:14px">In each pair: now on the left, new on the right</div><div style="display:grid;grid-template-columns:repeat(4,308px);gap:18px 24px">'+h+'</div><div style="display:grid;gap:16px;margin-top:20px">'+b+'</div></div>')
tones=('#F9DCC4','#F1C29B','#D9A06F','#B5784A','#8A5634','#5E3A24')
K=lambda src,k,t,W,blink=0: f'<div style="position:relative;width:{W}px;height:{2*W}px;flex:none">{kid(src,k,t,0,0,W,blink)}</div>'
l2=lambda t: f'<div style="font:700 24px Helvetica;margin:18px 0 8px">{t}</div>'
open('s2.html','w').write('<body style="margin:0;background:#FCE9EC;color:#1F2A44"><div style="padding:4px 20px;width:1440px"><div style="display:flex;gap:30px"><div>'+l2('Now')+'<div style="display:flex;gap:4px">'+K('now','boy',T[0],330)+K('now','girl',T[0],330)+'</div></div><div>'+l2('New')+'<div style="display:flex;gap:4px">'+K('new','boy',T[0],330)+K('new','girl',T[0],330)+'</div></div></div>'+l2('New, in all six skin colours')+'<div style="display:flex;gap:0">'+''.join(K('new','boy',t,118)+K('new','girl',t,118) for t in tones)+'</div>'+l2('Blinking, and the skeleton under the x-ray glass: now, then new')+'<div style="display:flex;gap:16px">'+K('new','boy',T[0],190,1)+K('new','girl',T[1],190,1)+''.join(f'<div style="background:#1E3358;border-radius:14px;height:380px;width:200px;text-align:center"><img src="{P}{s}/art/skeleton_2.webp" height="380"></div>' for s in ('now','new'))+'</div></div>')
