# sheets for the street and the buildings; the app's own numbers for the mock-ups (WorkshopScreen)
import os,json,math
P='file://'+os.getcwd()+'/'; ds=json.load(open('/Users/rimshad/AndroidStudioProjects/Alifba/content/activities/muslim-discoverers/muslim-discoverers.json'))['discoverers']; ds.sort(key=lambda d:d['order'])
F='font-family:Helvetica;color:#1F2A44'
u=720; w=1560; cw=6*u; INK='#6A3A12'
def im(s,n,x,y,W,H,o=1,tr='',al='50% 100%'): return f'<img src="{P}{s}/art/{n}.webp" style="position:absolute;left:{x}px;top:{y}px;width:{W}px;height:{H}px;object-fit:contain;object-position:{al};opacity:{o};transform:{tr}">'
def life(kind,bx):
    bw,bh=.48*u,.56*u; at=lambda x,y:(bx-.24*u+x*bw,.25*u+y*bh); s=''
    if kind=='beam': x,y=at(.5,.25); s=f'<path d="M{x} {y} L{x+.35*u} {y-.07*u} V{y+.07*u} Z" fill="#FFE98A" opacity=".5"/>'
    if kind=='clock-bird': x,y=at(.5,.05); s=f'<text x="{x-10}" y="{y-24}" font-size="{.05*u}" fill="{INK}">♪</text>'
    if kind=='glider':
        x,y=at(.5,-.15); x+=60; g=.07*u; s=f'<path d="M{x+g/2} {y} L{x-g/2} {y-g*.22} L{x-g*.3} {y} L{x-g/2} {y+g*.22} Z" fill="#fff" stroke="{INK}" stroke-width="1.5"/>'
    if kind=='steam': x,y=at(.65,.08); s=''.join(f'<circle cx="{x}" cy="{y-q*.12*u-(.012+.017*q)*u}" r="{(.0125+.0175*q)*u}" fill="#fff" opacity="{.85*(1-q)+.1}"/>' for q in (.1,.4,.75))
    if kind=='flag': x,y=at(.5,0); s=f'<path d="M{x} {y} V{y-.08*u}" stroke="{INK}" stroke-width="2"/><path d="M{x} {y-.08*u} q18 6 36 0 v{.03*u} q-18 6 -36 0 Z" fill="#3FA66B"/>'
    if kind=='herbs': s=''.join(f'<circle cx="{at(.1+.8*k/3,1)[0]}" cy="{at(0,1)[1]-.025*u}" r="{.025*u}" fill="#5BAA5B" stroke="{INK}" stroke-width="1.5"/>' for k in range(4))
    if kind=='dome': x,y=at(.5,.12); a=math.radians(-75); s=f'<path d="M{x} {y} L{x+.06*u*math.cos(a)} {y+.06*u*math.sin(a)}" stroke="{INK}" stroke-width="{.012*u}" stroke-linecap="round"/>'
    if kind=='astrolabe': x,y=at(.82,.30); r=.04*u; s=f'<circle cx="{x}" cy="{y}" r="{r}" fill="none" stroke="#D9A441" stroke-width="{.008*u}"/>'+''.join(f'<path d="M{x} {y} L{x+r*math.cos(a)} {y+r*math.sin(a)}" stroke="#D9A441" stroke-width="{.005*u}"/>' for a in (.4,1.97,3.54,5.11))
    return s
def street(src,pan,done=11,raising=None,night=0,W=w):
    n='new' if src=='new' else 'now'
    s=f'<div style="position:relative;width:{W}px;height:{u}px;overflow:hidden;border-radius:18px"><img src="{P}{n}/scenes/city.webp" style="position:absolute;left:{-pan}px;top:0;height:{u}px;width:{cw}px">'
    if done>=3: s+=im(n,'boat',W*.33 if W<2000 else (640 if pan<900 else 1010),.53*u,.14*u,.07*u)
    v=''
    for i,d in enumerate(ds):
        bx=d['building']['x']*cw-pan
        if not -.8*u<bx<W+.8*u: continue
        b=d['building']
        if i==raising: s+=im(n,'plot',bx-.23*u,.62*u,.46*u,.2*u)+f'<div style="position:absolute;left:{bx-.24*u}px;top:{.25*u}px;width:{.48*u}px;height:{.56*u}px;clip-path:inset(45% 0 0 0)"><img src="{P}{n}/art/{b["art"]}.webp" style="width:100%;height:100%"></div>'+im(n,'scaffold',bx-.25*u,.23*u,.5*u,.58*u)
        elif i<done:
            if b['life']=='windows': s+=f'<div style="position:absolute;left:{bx-.29*u}px;top:{.19*u}px;width:{.58*u}px;height:{.67*u}px;background:radial-gradient(closest-side,#FFD27A88,#FFD27A00)"></div>'
            s+=im(n,b['art'],bx-.24*u,.25*u,.48*u,.56*u)
            v+=life(b['life'],bx)
            if b['life']=='caravan': v+='</svg>'+im(n,'camel',bx-.27*u,.69*u,.144*u,.12*u)+f'<svg style="position:absolute;inset:0" width="{W}" height="{u}">'
            if b['life']=='students': v+='</svg>'+im(n,'townsfolk_1',bx-.17*u,.73*u,.08*u,.08*u,1,'scaleX(-1)')+im(n,'townsfolk_2',bx+.08*u,.73*u,.08*u,.08*u)+f'<svg style="position:absolute;inset:0" width="{W}" height="{u}">'
        else: s+=im(n,'plot',bx-.23*u,.62*u,.46*u,.2*u)
    s+=f'<svg style="position:absolute;inset:0" width="{W}" height="{u}">{v}</svg>'
    if done>2: s+=''.join(im(n,f'townsfolk_{k}',x*W,.82*u,.1*u,.1*u) for k,x in ((1,.24),(3,.5),(2,.93)))
    for d in ds:
        bx=d['building']['x']*cw-pan
        if -.8*u<bx<W+.8*u: s+=im(n,d['character']['sprite'],bx-.245*u,.71*u,.15*u,.26*u)
    if night:
        s+=f'<div style="position:absolute;inset:0;background:#0E1A3A;opacity:.55"></div>'
        for d in ds:
            bx=d['building']['x']*cw-pan; s+=f'<div style="position:absolute;left:{bx-.29*u}px;top:{.19*u}px;width:{.58*u}px;height:{.67*u}px;background:radial-gradient(closest-side,#FFD27A88,#FFD27A00)"></div>'+''.join(f'<div style="position:absolute;left:{bx-.24*u+q*.48*u-16}px;top:{.25*u-16}px;width:32px;height:32px;border-radius:50%;background:radial-gradient(#FFE066 38%,#FFE06655 42%,#FFE06655)"></div>' for q in (.25,.5,.75))
    return s+'</div>'
T=lambda t:f'<div style="font:700 44px Helvetica;margin:26px 0 12px">{t}</div>'
pg=lambda fn,b,z=.5:open(fn,'w').write(f'<body style="margin:0;background:#fff;{F}"><div style="padding:4px 36px 0;zoom:{z}">{b}</div>')
NAMES={d['building']['art']:d['building']['name'] for d in ds}
c=lambda s,n,W,H:f'<img src="{P}{s}/art/{n}.webp" style="width:{W}px;height:{H}px;object-fit:contain;object-position:50% 100%">'
h=''.join(f'<div><div style="font:700 21px Helvetica;margin-bottom:6px">{NAMES[d["building"]["art"]]}</div><div style="display:flex;gap:6px;background:#DDEBF3;border-radius:16px;padding:10px 6px">{c("now",d["building"]["art"],210,245)}{c("new",d["building"]["art"],210,245)}</div></div>' for d in ds)
h+=''.join(f'<div><div style="font:700 21px Helvetica;margin-bottom:6px">{t}</div><div style="display:flex;gap:6px;background:#DDEBF3;border-radius:16px;padding:10px 6px">{c("now",n,210,150)}{c("new",n,210,150)}</div></div>' for n,t in (('plot','Empty plot'),('scaffold','Scaffold'),('boat','Boat'),('camel','Camel')))
open('s3.html','w').write(f'<body style="margin:0;background:#fff;{F}"><div style="padding:18px"><div style="font:700 25px Helvetica;margin-bottom:14px">In each pair: now on the left, new on the right</div><div style="display:grid;grid-template-columns:repeat(3,438px);gap:18px 20px">{h}</div></div>')
W2=2600
pg('s4.html',T('Now, when the city is finished')+street('now',.02*cw,W=W2)+T('New, the same place')+street('new',.02*cw,W=W2)+T('New, the rest of the street')+street('new',cw-W2,W=W2)+T('At the start, one building going up, and the night tour')+'<div style="display:flex;gap:20px">'+street('new',.0*cw,1,1,W=1290)+street('new',.42*cw,11,night=1,W=1290)+'</div>')

pg('s5.html',street('new',.05*cw,W=1560)+'<div style="height:20px"></div>'+street('new',.53*cw,W=1560),1)
