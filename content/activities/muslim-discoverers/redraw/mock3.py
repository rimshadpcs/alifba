# the mini games put together with the apps' own numbers (WorkshopGames), at a phone's and an iPad's panel size
import os,math,json
P='file://'+os.getcwd()+'/'
class G:
    def __init__(s,src,w,h): s.src,s.w,s.h,s.o=src,w,h,''
    def im(s,n,cx,cy,W,H,rot=0,al='50% 50%',o=1,fit='contain'): s.o+=f'<img src="{P}{s.src}/art/{n}.webp" style="position:absolute;left:{cx-W/2}px;top:{cy-H/2}px;width:{W}px;height:{H}px;object-fit:{fit};object-position:{al};transform:rotate({rot}deg);opacity:{o}">'
    def sv(s,t): s.o+=f'<svg style="position:absolute;inset:0;overflow:visible" width="{s.w}" height="{s.h}">{t}</svg>'
    def lab(s,t,x,y,z=13): s.o+=f'<div style="position:absolute;left:{x}px;top:{y}px;transform:translate(-50%,-50%);background:#fff;border-radius:20px;padding:2px 9px;font:700 {z}px Helvetica;box-shadow:0 1px 3px #0003;white-space:nowrap">{t}</div>'
INK='#2B2B33'
def pinhole(g):
    w,h=g.w,g.h; g.sv(f'<circle cx="{.22*w}" cy="{.55*h}" r="{.31*h}" fill="#FFF3B0"/>'); g.im('palm_tree',.22*w,.55*h,.4*w,.45*h); g.im('pinhole_box',.68*w,.55*h,.48*w,.6*h); g.im('palm_tree',.76*w,.55*h,.3*w,.3*h,180)
    a,b=.22*w,.45*w; k=(.9*w-b)/(b-a)
    def L(y): d=.55*h-y; kk=min(k,.28*h/abs(d)); return f'M{a} {y} L{b} {.55*h} L{b+(b-a)*kk} {.55*h+d*kk}'
    g.sv(f'<path d="{L(.325*h)} {L(.775*h)}" fill="none" stroke="#FFD43B" stroke-width="2"/><rect x="{b-3}" y="{.25*h}" width="6" height="{.6*h}" rx="3" fill="{INK}" opacity=".3"/><rect x="{b-max(.0225*w,10)}" y="{.49*h}" width="{max(.045*w,20)}" height="{.12*h}" rx="6" fill="{INK}"/><circle cx="{b}" cy="{.55*h}" r="4" fill="#fff"/>')
def clock(g):
    w,h=g.w,g.h; Q=('elephant','water_tank','float_bowl','tower','clock_bird'); sh=.17*h
    for i,n in enumerate(Q):
        sw=(1-.12*i)*.5*w; y=.925*h-(i+1)*sh
        g.sv(f'<rect x="{.62*w-sw/2}" y="{y}" width="{sw}" height="{sh}" rx="10" fill="none" stroke="{INK}" stroke-opacity=".35" stroke-width="2" stroke-dasharray="7 5"/>'); g.im(n,.62*w,y+sh/2,sw*.94,sh*.94); g.im(n,.15*w,(4-i+.5)*h/5,.22*w,min(h/5*.85,sh),o=.45)
def glide(g):
    w,h=g.w,g.h; g.im('hill',.225*w,.775*h,.45*w,.45*h,al='0% 100%')
    def gl(x,y,rot,tail):
        g.o+=f'<div style="position:absolute;left:{x}px;top:{y}px;transform:rotate({rot}deg)">'
        if tail: g.im('glider_tail',-.14*w,.025*h,.1*w,.1*h)
        g.im('glider_body',0,0,.24*w,.096*w); g.im('glider_wing_left',-.09*w,-.035*h,.2*w,.13*h); g.im('glider_wing_right',.09*w,-.035*h,.2*w,.13*h); g.o+='</div>'
    gl(.22*w,.5*h,0,False); gl(.6*w,.62*h,6,True)
    for n,y in (('glider_wing_left',.24),('glider_wing_right',.5),('glider_tail',.76)): g.im(n,.88*w,y*h,.17*w,.14*h)
def build(g):
    w,h=g.w,g.h; fx,fy,fw,fh=.19*w,.09*h,.62*w,.78*h; g.im('library_frame',fx+fw/2,fy+fh/2,fw,fh)
    for s,n,c in ((0,'brick',8),(1,'book',4)):
        per=4 if s==0 else 3; b=(.5,.92) if s==0 else (.08,.5); cw=.8*fw/per; ch=(b[1]-b[0])*fh/2
        for j in range(c):
            r,k=divmod(j,per); y=fy+b[0]*fh+((b[1]-b[0])*fh-(r+1)*ch if s==0 else r*ch); g.im(n,fx+.1*fw+(k+.5)*cw,y+ch/2,cw*.92,ch*.92)
    for q in range(2): g.im('book',.86*w+4*q,.82*h-6*q,.12*w,.13*h)
    g.lab('4 / 6',.86*w,.66*h)
def route(g):
    w,h=g.w,g.h; S=(('Tangier',.40,.38),('Cairo',.53,.42),('Makkah',.58,.50),('Delhi',.71,.45),('China',.82,.38)); g.o+=f'<img src="{P}{g.src}/art/world_map.webp" style="position:absolute;width:{w}px;height:{h}px;border-radius:16px">'
    p=[(x*w,y*h) for _,x,y in S]; hx=p[2][0]*.5+p[3][0]*.5; hy=p[2][1]*.5+p[3][1]*.5
    g.sv('<path d="M'+' L'.join(f'{a} {b}' for a,b in p)+f'" fill="none" stroke="{INK}" stroke-opacity=".65" stroke-width="3" stroke-dasharray="2 9" stroke-linecap="round"/><path d="M'+' L'.join(f'{a} {b}' for a,b in p[:3]+[(hx,hy)])+'" fill="none" stroke="#E0A73A" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/>'+''.join(f'<circle cx="{a}" cy="{b}" r="8" fill="{"#E0A73A" if i<3 else "#fff"}" stroke="{INK}" stroke-width="2"/>' for i,(a,b) in enumerate(p)))
    for (n,_,_),(a,b) in zip(S,p): g.lab(n,a,b+20,12)
    g.im('traveller',hx,hy-.05*h,.1*h,.1*h); g.lab('16 years',56,24,17)
def balance(g):
    w,h=g.w,g.h; g.im('balance_scale',.5*w,.725*h,.5*w,.55*h,al='50% 100%'); px,py=.5*w,.38*h; half=.32*w; pw=.24*w; bl=min(.07*w,.11*h); t=''
    for s in (-1,1):
        x=px+s*half; y=py+.16*h; t+=f'<path d="M{x} {py} L{x-pw/2} {y} M{x} {py} L{x+pw/2} {y}" stroke="{INK}" stroke-opacity=".7" stroke-width="2"/><path d="M{x-pw/2} {y} Q{x} {y+18} {x+pw/2} {y} Z" fill="#C9A05A" stroke="{INK}" stroke-width="2"/>'
        for i,(l,c) in enumerate((('?','#7B5CD6'),('2','#7F93AE')) if s<0 else (('3','#7F93AE'),('1','#E0A73A'),('3','#E0A73A'))):
            n=2 if s<0 else 3; X=x+(i-(n-1)/2)*(bl+4); t+=f'<rect x="{X-bl/2}" y="{y-3-bl}" width="{bl}" height="{bl}" rx="{bl*.22}" fill="{c}" stroke="{INK}" stroke-opacity=".55" stroke-width="2"/><text x="{X}" y="{y-3-bl*.34}" font-size="{bl*.45}" font-weight="700" fill="#fff" text-anchor="middle">{l}</text>'
    t+=f'<rect x="{.1*w}" y="{.835*h}" width="{.8*w}" height="{.15*h}" rx="14" fill="#fff" fill-opacity=".75" stroke="#E0A73A" stroke-opacity=".6" stroke-width="2"/>'
    g.sv(t+f'<path d="M{px-half} {py} H{px+half}" stroke="{INK}" stroke-width="11" stroke-linecap="round"/><path d="M{px-half} {py} H{px+half}" stroke="#B07A3C" stroke-width="7" stroke-linecap="round"/><circle cx="{px}" cy="{py}" r="9" fill="#E0A73A" stroke="{INK}" stroke-width="2"/>')
ANDROID=False
def distil(g):
    w,h=g.w,g.h; jh=min(.3*h,.28*w); jw=jh*300/420; jx,jy=.8*w,.7*h; n=(.3*w,.38*h); e=(jx,jy-jh/2-.04*h); L=math.hypot(e[0]-n[0],e[1]-n[1]); th=(e[1]-n[1])/.6; g.im('cooling_tube',(n[0]+e[0])/2,(n[1]+e[1])/2,e[0]-n[0],th,fit='fill') if ANDROID else g.im('cooling_tube',(n[0]+e[0])/2,(n[1]+e[1])/2,L,.07*h,math.degrees(math.atan2(e[1]-n[1],e[0]-n[0])),fit='fill')
    g.im('jar',jx,jy,jw,jh); gh=jh*.72; g.sv(f'<rect x="{jx-jw*.35}" y="{jy-jh*.3+gh*.4}" width="{jw*.7}" height="{gh*.6}" rx="6" fill="#8FD3F4" opacity=".7"/>'); g.im('burner',.22*w,.82*h,.2*w,.2*h); g.im('flask_muddy',.22*w,.55*h,.25*w,.4*h)
    fx,fb,fw,fh=.22*w,.765*h,.05*w,.09*h; t=f'<path d="M{fx} {fb-fh} Q{fx+fw*.6} {fb-fh*.45} {fx+fw/2} {fb-fw/2} A{fw/2} {fw/2} 0 0 1 {fx-fw/2} {fb-fw/2} Q{fx-fw*.6} {fb-fh*.45} {fx} {fb-fh} Z" fill="#FF9A2E"/>'
    for k in range(6): u=k/6; t+=f'<circle cx="{fx+math.sin(k*1.7)*.035*w}" cy="{.69*h-u*.22*h}" r="{3+k%3}" fill="none" stroke="#fff" stroke-width="2"/>'
    for k in range(4): u=k/4+.1; r=.025*h*(.6+.6*u); t+=f'<circle cx="{n[0]+(e[0]-n[0])*u}" cy="{n[1]+(e[1]-n[1])*u-.02*h}" r="{r}" fill="#fff" opacity=".8"/>'
    g.sv(t+f'<ellipse cx="{e[0]}" cy="{e[1]+.05*h}" rx="4" ry="5" fill="#4FB3E8"/>')
def site(g):
    w,h=g.w,g.h; g.o+=f'<img src="{P}{g.src}/art/city_map.webp" style="position:absolute;width:{w}px;height:{h}px;border-radius:16px">'
    for n,x,y in (('Market',.25,.32),('River',.72,.28),('Garden',.28,.70),('Hill',.74,.66)):
        X,Y=x*w,y*h; g.sv(f'<path d="M{X} {Y-.07*h} V{Y}" stroke="{INK}" stroke-width="3"/><circle cx="{X}" cy="{Y-.07*h}" r="5" fill="none" stroke="{INK}" stroke-width="3"/>'); g.im('meat_fresh' if n=='Hill' else 'meat_spoiled',X,Y+.06*h,.12*h,.12*h); g.lab(n,X,Y-.07*h-16,12)
    g.im('hospital',.9*w,.62*h,.3*h,.3*h)
def doctor(g):
    w,h=g.w,g.h; J=json.load(open('/Users/rimshad/AndroidStudioProjects/Alifba/content/activities/muslim-discoverers/muslim-discoverers.json')); pr=[d for d in J['discoverers'] if d['id']=='ibn-sina'][0]['interaction']['pairs']; r=h/4
    for i,p in enumerate(pr):
        for x,W,a,t,c,y in ((.18*w,.3*w,f'patient_{i+1}',p['problem'],'#FDEFE3',i),((.49*w,.28*w,f'habit_{i+1}',p['habit'],'#E6F4EA',i) if i<2 else (.825*w,.28*w,f'habit_{i+1}',p['habit'],'#E6F4EA',3-i))):
            H=r*.86; Y=(y+.5)*r; g.o+=f'<div style="position:absolute;left:{x-W/2}px;top:{Y-H/2}px;width:{W}px;height:{H}px;box-sizing:border-box;border-radius:14px;background:{c};border:1.5px solid #2B2B3340"></div>'; s=min(H*.85,W*.4); g.im(a,x-W/2+8+s/2,Y,s,H*.85); g.o+=f'<div style="position:absolute;left:{x-W/2+16+s}px;top:{Y}px;width:{W-s-22}px;transform:translateY(-50%);font:700 12px Helvetica">{t}</div>'
def astro(g):
    w,h=g.w,g.h; s=.8*min(w,h); cx,cy=w/2,h/2+.04*s; g.im('astrolabe_base',cx,cy,s,s)
    for k,a,c in ((0,40,'#E5484D'),(1,-70,'#3A86FF')):
        r=(.45-.13*k)*s; g.o+=f'<div style="position:absolute;left:{cx}px;top:{cy}px;transform:rotate({a}deg)">'; g.im(f'astrolabe_ring_{k+1}',0,0,2*r,2*r); q=.055*s; g.o+=f'<div style="position:absolute;left:{-q/2}px;top:{-.9*r-q/2}px;width:{q}px;height:{q}px;box-sizing:border-box;border-radius:50%;background:{c};border:2px solid #fff"></div>'
        if k: g.im('bright_star',0,-(r-.08*s),.12*s,.12*s)
        g.o+='</div>'
    t=cy-s/2-4; g.sv(f'<path d="M{cx} {cy-s/2} V{cy}" stroke="#E0A73A" stroke-opacity=".6" stroke-width="3" stroke-dasharray="8 6"/><path d="M{cx-11} {t-14} H{cx+11} L{cx} {t+6} Z" fill="#E0A73A" stroke="{INK}" stroke-width="2"/>')
GAMES=(('The dark box',pinhole),('The elephant clock',clock),('The glider',glide),('The library',build),("Ibn Battuta's journey",route),('The scales',balance),('Muddy water',distil),('Where to build the hospital',site),('Helping the patients',doctor),('The astrolabe',astro))
def panel(fn,src,w,h):
    g=G(src,w,h); fn(g); return f'<div style="position:relative;width:{w+32}px;height:{h+64}px;box-sizing:border-box;border-radius:26px;background:#FFFBF2;color:#2B2B33;border:3px solid #E0A73A;overflow:hidden;flex:none"><div style="position:absolute;left:13px;top:45px;width:{w}px;height:{h}px">{g.o}</div></div>'
def page(fn,items,w,h,z,heads=True):
    b=''.join(f'<div style="font:700 26px Helvetica;margin:16px 0 8px">{t}</div><div style="display:flex;gap:18px">{panel(k,"now",w,h)}{panel(k,"new",w,h)}</div>' for t,k in items)
    open(fn,'w').write(f'<body style="margin:0;background:#8FA0B4;color:#fff;font-family:Helvetica"><div style="zoom:{z};padding:10px 20px"><div style="display:flex;gap:18px;font:700 30px Helvetica"><div style="width:{w+32}px">Now</div><div>New</div></div>{b}</div>')
page('g1.html',GAMES,690,185,.95)
C=lambda t,k,w,h:f'<div style="font:700 22px Helvetica;margin-bottom:6px">{t}</div>'
def ipad():
    b=''
    for t,k in GAMES: b+=f'<div><div style="font:700 44px Helvetica;margin:10px 0 8px">{t}</div><div style="display:flex;gap:14px">{panel(k,"now",788,560)}{panel(k,"new",788,560)}</div></div>'
    open('g3.html','w').write(f'<body style="margin:0;background:#8FA0B4;color:#fff;font-family:Helvetica"><div style="zoom:.42;padding:20px 30px"><div style="font:700 44px Helvetica;margin-bottom:10px">In each pair: now on the left, new on the right</div><div style="display:grid;grid-template-columns:1fr 1fr;gap:26px 60px">{b}</div></div>')
ipad()
N=dict(pinhole_box='Dark box',palm_tree='Palm tree',elephant='Elephant',water_tank='Water tank',float_bowl='Floating bowl',tower='Clock tower',clock_bird='Clock bird',hill='Hill',glider_body='Glider',glider_wing_left='Left wing',glider_wing_right='Right wing',glider_tail='Tail',library_frame='Library',brick='Brick',book='Book',world_map='World map',balance_scale='Scales stand',flask_muddy='Muddy flask',burner='Burner',cooling_tube='Cooling tube',jar='Jar',city_map='City map',meat_fresh='Fresh meat',meat_spoiled='Spoiled meat',hospital='Hospital',habit_1="Good night's sleep",habit_2='Clean hands',habit_3='Fruit and vegetables',habit_4='Fresh air',astrolabe_base='Astrolabe',astrolabe_ring_1='Outer ring',astrolabe_ring_2='Inner ring',bright_star='Bright star')
print(len(N)); im=lambda s,n:f'<img src="{P}{s}/art/{n}.webp" style="width:166px;height:150px;object-fit:contain">'
h=''.join(f'<div><div style="font:700 19px Helvetica;margin-bottom:5px">{t}</div><div style="display:flex;gap:6px;background:#DDEBF3;border-radius:14px;padding:8px 6px">{im("now",n)}{im("new",n)}</div></div>' for n,t in N.items())
open('g4.html','w').write(f'<body style="margin:0;background:#fff;color:#1F2A44"><div style="padding:18px"><div style="font:700 25px Helvetica;margin-bottom:12px">In each pair: now on the left, new on the right</div><div style="display:grid;grid-template-columns:repeat(4,350px);gap:16px 14px">{h}</div></div>')

ANDROID=True; r1=panel(distil,'new',690,185)+panel(distil,'new',788,560); ANDROID=False; r2=panel(distil,'new',690,185)+panel(distil,'new',788,560)
open('g5.html','w').write(f'<body style="margin:0;background:#8FA0B4"><div style="zoom:.7;display:flex;gap:14px;flex-wrap:wrap;width:1620px">{r1}{r2}</div>')
