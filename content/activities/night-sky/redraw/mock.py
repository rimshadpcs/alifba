# phone-size mock-ups from the app's own numbers (SkyScreen, SkyInteractions, SkyFinale)
import math,sys
w,u=1560,720
def im(n,cx,cy,W,H,o=1,rot=0,fit=True,src='new'): return f'<img src="{src}/{n}.webp" style="position:absolute;left:{cx-W/2}px;top:{cy-H/2}px;width:{W}px;height:{H}px;object-fit:{"contain" if fit else "fill"};object-position:bottom;opacity:{o};transform:rotate({rot}deg)">'
def fr(s,pan=0,dim=0,src='new'): return f'<div style="position:relative;width:{w}px;height:{u}px;overflow:hidden;background:#0B1530"><img src="{src}/scenes/night-panorama.webp" style="position:absolute;left:{-pan}px;height:{u}px;width:{cw}px">'+(im('town_lights_on',.5*cw-pan,.65*u,.9*u,.3*u,1,0,False,src))+f'<div style="position:absolute;inset:0;background:#0B1530;opacity:{dim}"></div>{s}</div>'
cw=5760/1080*u
def cir(x,y,r,c): return f'<div style="position:absolute;left:{x-r}px;top:{y-r}px;width:{2*r}px;height:{2*r}px;border-radius:50%;background:{c}"></div>'
pos=(.12,.25,.38,.5,.6,.7,.8,.88,.95)
def won(pan,found,src='new'): return ''.join(im('star_gold' if i in found else 'glow',p*cw-pan,(.22 if i%2==0 else .4)*u,(.08 if i in found else .16)*u,(.08 if i in found else .16)*u,1,0,True,src) for i,p in enumerate(pos))
A=lambda src:fr(won(0,(0,),src),0,0,src); B=lambda src:fr(won(cw/2-w/2,(3,),src),cw/2-w/2,0,src); C=lambda src:fr(won(cw-w,(),src),cw-w,0,src)
moon=lambda src:fr(f'<svg style="position:absolute;inset:0" width="{w}" height="{u}"><path d="M{.12*w} {.42*u} L{.62*w} {.36*u}" stroke="#FFE27A" stroke-opacity=".45" stroke-width="{.06*u}"/><path d="M{.62*w} {.36*u} L{.84*w} {.82*u}" stroke="#FFE27A" stroke-opacity=".3" stroke-width="{.04*u}"/></svg>'+im('sun',.12*w,.42*u,.26*u,.26*u,1,0,True,src)+im('moon',.62*w,.36*u,.22*u,.22*u,1,0,True,src)+im('earth',.84*w,.82*u,.18*u,.18*u,1,0,True,src),400,.55,src)
def dial(src):
    x,y=.86*w,.72*u; return fr(''.join(cir(.42*w+r*u*math.cos(a),.45*u+r*u*math.sin(a),4,'#fff') for r,a in ((.1,1),(.2,2),(.3,3),(.25,4.4),(.34,5.3),(.15,5.9)))+im('star_bright',.42*w,.45*u,.05*u,.05*u,1,0,True,src)+im('clock_dial',x,y,.22*u,.22*u,1,0,True,src)+f'<svg style="position:absolute;inset:0" width="{w}" height="{u}"><path d="M{x} {y} L{x+.053*u} {y-.053*u}" stroke="#1F2A44" stroke-width="{.012*u}" stroke-linecap="round"/><circle cx="{x}" cy="{y}" r="{.012*u}" fill="#1F2A44"/></svg>',1600,.55,src)
def tel(src):
    P=('venus','mars','jupiter','saturn'); s=''
    for i,p in enumerate(P):
        x,y=(i+1)/5*w,(.30 if i%2==0 else .52)*u
        s+=im('planet_'+p,x,y,.16*u,.16*u,1,0,True,src)+im('telescope_lens',x,y,.32*u,.32*u,1,0,True,src)+f'<div style="position:absolute;left:{x-100}px;top:{y+.06*u-12}px;width:200px;text-align:center;color:#fff;font:700 22px Helvetica">{p.title()}</div>'
    return fr(s,2300,.55,src)
def milk(src,on): return fr((im('milky_way',.5*w,.35*u,1.2*w,.5*u,1,-20,False,src) if not on else '')+im('town_lights_on' if on else 'town_lights_off',.5*w,.7*u,.6*w,.5*u,1,0,True,src),2280,.55,src)
glowt=lambda src:fr(''.join(cir(x*w,.8*u,.17*u,'radial-gradient(#FFD27Abf,#FFD27A00 70%)')+im(n,x*w,.8*u,.2*u,.2*u,1,0,True,src)+im('star_bright',x*w,.2*u,.06*u,.06*u,1,0,True,src) for n,x in (('ship',.33),('caravan_camp',.67)))+im('shooting_star',.5*w,.35*u,.2*u,.08*u,1,25,True,src),1000,.55,src)
def fin(src,dawn,pos_=0):
    sky='#0B1530' if not dawn else 'linear-gradient(#8FB8E8,#FFE3B0 50%,#FFB38A)'
    x,y=(.28*w,.86*u) if not pos_ else (.42*w,.6*u); k=1 if not pos_ else .68
    return f'<div style="position:relative;width:{w}px;height:{u}px;overflow:hidden"><img src="{src}/finale_desert.webp" style="position:absolute;width:{w}px;height:{u}px;object-fit:cover"><div style="position:absolute;left:0;top:0;width:{w}px;height:{.4*u}px;background:{sky}"></div>'+im('star_bright',.5*w,.1*u,.07*u,.07*u,0 if dawn else 1,0,True,src)+im('town_gate',.5*w,.32*u,.6*u,.2*u,1,0,True,src)+im('caravan',x,y,.4*u*k,.16*u*k,1,0,True,src)+'</div>'
def page(fn,items): open(fn,'w').write('<body style="margin:0;background:#fff"><div style="display:grid;grid-template-columns:1560px 1560px;gap:16px;zoom:.5">'+''.join(items)+'</div>')

def lab(t): return f'<div style="font:700 44px Helvetica;color:#1F2A44;padding:10px 4px 0">{t}</div>'
page('s1.html',[lab('Now'),lab('New')]+[x for f in (A,B,C,lambda s:fin(s,0)) for x in (f('now'),f('new'))])
page('s3.html',[lab("The moon's light"),lab('The star that stays still'),moon('new'),dial('new'),lab('Wandering lights'),lab('Stars to find the way, shooting stars'),tel('new'),glowt('new'),lab('A river of stars: lights on'),lab('Lights off'),milk('new',1),milk('new',0),lab('Leading the caravan home'),lab('Dawn'),fin('new',0,1),fin('new',1,1)])
N=(('glow','Wonder glow'),('star_gold','Found star'),('star_bright','Bright star'),('moon','Moon'),('sun','Sun'),('earth','Earth'),('clock_dial','Night clock'),('telescope_lens','Telescope'),('planet_venus','Venus'),('planet_mars','Mars'),('planet_jupiter','Jupiter'),('planet_saturn','Saturn'),('ship','Ship'),('caravan_camp','Camp'),('caravan','Caravan'),('town_gate','Town gate'))
c=lambda src,n,w=150: f'<div style="width:{w}px;height:150px;background:#2A3670;border-radius:14px;display:flex;align-items:center;justify-content:center"><img src="{src}/{n}.webp" style="max-width:{w-10}px;max-height:140px"></div>'
h=''.join(f'<div><div style="font:700 19px Helvetica;color:#1F2A44;margin:0 0 6px">{t}</div><div style="display:flex;gap:8px">{c("now",n)}{c("new",n)}</div></div>' for n,t in N)
b=''.join(f'<div><div style="font:700 19px Helvetica;color:#1F2A44;margin:0 0 6px">{t}</div><div style="display:flex;gap:8px"><div style="background:#2A3670;border-radius:14px;padding:10px"><img src="now/{n}.webp" style="width:628px;display:block"></div><div style="background:#2A3670;border-radius:14px;padding:10px"><img src="new/{n}.webp" style="width:628px;display:block"></div></div></div>' for n,t in (('town_lights_on','Town, lights on'),('town_lights_off','Town, lights off'),('milky_way','Milky Way'),('shooting_star','Shooting star')))
open('s2.html','w').write('<body style="margin:0;background:#fff"><div style="padding:18px;width:1304px"><div style="font:700 24px Helvetica;color:#1F2A44;margin-bottom:14px">In each pair: now on the left, new on the right</div><div style="display:grid;grid-template-columns:repeat(4,308px);gap:18px 24px">'+h+'</div><div style="display:grid;gap:16px;margin-top:20px">'+b+'</div></div>')
