# Muslim discoverers: the 11 discoverers (400 x 680), the townsfolk, the traveller and the patients.
# Each figure stands with its feet on the picture's bottom edge. Light from the top right: the left side is a step darker.
from kit import *
import json
INK='#33231B'
SK=dict(light=('#F4CDA6','#E0AC80','#FBDFC0','#CB9468'),tan=('#E8B98C','#D09A69','#F3CFA8','#B98150'),olive=('#D9A574','#BF8855','#E8BC8E','#A67142'),brown=('#B97F52','#9C663C','#CD9668','#84532E'),deep=('#8C5A38','#724527','#A36E48','#5E371D'))
BEARD=dict(grey=('#B9B7B8','#9A989C','#D6D4D3'),white=('#F2EFEA','#D2CEC9','#FFFFFF'),brown=('#7A4E30','#5E3A22','#966544'),dark=('#3E2C25','#2B1D18','#5C443A'),black=('#33292B','#221A1D','#4F4144'))
def shape(d,c,s=''): return pa(d,c)+clip(d,s)
HEAD='M25 5.2 C33.6 5.2 38.8 11 38.8 19 C38.8 27.6 32.6 33 25 33 C17.4 33 11.2 27.6 11.2 19 C11.2 11 16.4 5.2 25 5.2 Z'
def L(d,c,w,o=1): return ln(d,c,w,o).replace(f'stroke-width="{f(w)}"',f'stroke-width="{w}"')
def eyes(brow='#5E3A22',look=0,lid=None,cheek='#EE9484',sk=None,bw=.95,age=0):
    s=''
    for d in (-1,1):
        x=25+d*5.4+look
        s+=el(25+d*8.6,23.9,2.6,1.6,cheek,0,.5)
        if lid=='shut': s+=L(f'M{x-2} 20.3 Q{x} 22.2 {x+2} 20.3',INK,.85)
        else:
            s+=el(x,20,2.05,2.5,INK)+el(x+.65,19,.8,.9,'#FFFFFF')+el(x-.6,21.1,.4,.45,'#FFFFFF',0,.75)
            if lid=='half': yi,yo=18.5,20.3; ya,yb=(yi,yo) if d>0 else (yo,yi); s+=pa(f'M{x-3} 16.6 H{x+3} V{yb+.1} Q{x} {(ya+yb)/2-.5} {x-3} {ya+.1} Z',sk[0])+L(f'M{x-2.4} {ya} Q{x} {(ya+yb)/2-.5} {x+2.4} {yb}',INK,.7)
        if age: s+=L(f'M{x+d*3.6} 19.4 l{d*1.3} -.6 M{x+d*3.6} 20.7 l{d*1.3} .3',sk[1],.45)
    return s
def brows(c,w=1,kind='up',look=0):
    s=''
    for d in (-1,1):
        x=25+d*5.4+look; i,o_=(15.6,15.9) if kind=='up' else (14.4,16.3)
        a,b=(x-2.2,x+2.2); ya,yb=(i,o_) if d>0 else (o_,i); s+=L(f'M{a} {ya} Q{x} {13.9 if kind=="up" else 14.2} {b} {yb}',c,w)
    return s
def mouth(kind='open',y=0,dark='#8E3F3A'):
    if kind=='open':
        m=f'M22 {26+y} Q25 {27+y} 28 {26+y} Q27.6 {29.5+y} 25 {29.5+y} Q22.4 {29.5+y} 22 {26+y} Z'
        return shape(m,dark,pa(f'M20 {25+y} H30 V{26.7+y} Q25 {27.5+y} 20 {26.7+y} Z','#FFFFFF')+el(25,29.8+y,1.8,1.1,'#EE8A83'))
    if kind=='smile': return L(f'M21.8 {26.5+y} Q25 {29.4+y} 28.2 {26.5+y}',dark,.95)
    if kind=='sad': return L(f'M22.6 {28.6+y} Q25 {26.4+y} 27.4 {28.6+y}',dark,.95)
    if kind=='yawn': return shape(f'M25 {25.4+y} C27.6 {25.4+y} 28.6 {27.4+y} 28.4 {29+y} C28.2 {31.2+y} 26.8 {32+y} 25 {32+y} C23.2 {32+y} 21.8 {31.2+y} 21.6 {29+y} C21.4 {27.4+y} 22.4 {25.4+y} 25 {25.4+y} Z',dark,el(25,31.6+y,2.4,1.5,'#EE8A83'))
def nose(k,y=0): return L(f'M23.9 {23.2+y} Q25 {24.2+y} 26.1 {23.2+y}',k[3],.8)
def head(k,ears=True):
    s=''.join(el(25+d*13.7,20.6,2.4,3,k[0] if d>0 else k[1])+el(25+d*13.9,20.8,1.1,1.6,k[1] if d>0 else k[3]) for d in (-1,1)) if ears else ''
    return s+shape(HEAD,k[0],pa('M8 0 H16.6 C12.6 8 12.6 26 19 34 H8 Z',k[1],.5)+el(32,12,7,5,k[2],0,.5))
def beard(kind,c): # up to the cheeks, round the mouth
    b,d,l=BEARD[c]
    low={'short':'C38 29 33.6 36 25 36.4 C16.4 36 12 29 11.2 17.6','round':'C39 31 34.6 41 25 41.6 C15.4 41 11 31 11.2 17.6','point':'C39 30 33.4 38 25 46.4 C16.6 38 11 30 11.2 17.6','long':'C39.6 32 36.4 45 25 50.4 C13.6 45 10.4 32 11.2 17.6'}[kind]
    p=f'M38.8 17.6 {low} C13.2 19.6 13 24.8 16.4 26.6 C18.4 27.2 20.4 24.6 22.6 24.4 Q25 23.9 27.4 24.4 C29.6 24.6 31.6 27.2 33.6 26.6 C37 24.8 36.8 19.6 38.8 17.6 Z'
    s=shape(p,b,pa('M6 10 H15 C14 28 18 40 25 52 H6 Z',d,.9)+(L('M28.4 33.4 C28 36 27.2 38.4 25.8 40.8 M32.6 30.6 C32.4 34 31 37.6 29 40.4',d,.7,.7) if kind!='short' else ''))
    return s+L('M19 26.4 C21 26 22.6 24.9 25 25.3 C27.4 24.9 29 26 31 26.4',l,.8,.75)
def turban(c,k=1,cap=None,tail=False,gem=None): # c: base, dark, light. k widens it. cap: the colour of the cap inside
    b,d,l=c; w=16.4*k; t=-6.2*k
    s=''
    if cap: s+=shape(f'M{25-7*k} {t+3} C{25-7*k} {t-4.6} {25+7*k} {t-4.6} {25+7*k} {t+3} Z',cap[0],pa(f'M0 -20 H{25-3*k} V6 H0 Z',cap[1]))
    p=f'M{25-w+1.6} 13.4 C{25-w-3} {5} {25-w*.62} {t} 25 {t} C{25+w*.62} {t} {25+w+3} 5 {25+w-1.6} 13.4 C{25+w*.6} 9.4 {25+w*.3} 8.4 25 8.4 C{25-w*.3} 8.4 {25-w*.6} 9.4 {25-w+1.6} 13.4 Z'
    s+=shape(p,b,pa(f'M{25-w-4} -20 H{25-w*.55} C{25-w*.9} -2 {25-w*.8} 8 {25-w*.5} 16 H{25-w-4} Z',d)
        +pa(f'M{25-w*.2} {t-1} C{25+w*.3} {t+3} {25+w*.8} 2 {25+w*1.05} 11 L{25+w*1.2} 4 L{25+w*.6} {t-2} Z',l,.75)
        +L(f'M{25-w*.95} 7.6 C{25-w*.4} {1.2} {25+w*.3} {-1.6} {25+w*.72} {t+3.4}',d,.95)+L(f'M{25-w*.86} 2.6 C{25-w*.4} {-2.2} {25} {-4} {25+w*.36} {t+.8}',d,.85,.8)
        +L(f'M{25-w*.62} 10.4 C{25-w*.1} 4.8 {25+w*.6} 2.6 {25+w*.98} .4',d,1)+L(f'M{25-w*.02} 8.4 C{25+w*.4} 6.6 {25+w*.8} 5.6 {25+w*1.08} 5.2',d,.85,.8))
    if gem: s+=ci(25,5.6,1.7,gem)+ci(25.5,5.1,.55,'#FFFFFF',.8)
    return s
def cap(c): # a soft round cap
    b,d,l=c; p='M11 13 C9.4 1 16 -4.6 25 -4.6 C34 -4.6 40.6 1 39 13 Q25 5.4 11 13 Z'
    return shape(p,b,pa('M5 -10 H17.4 C13.4 0 13 6 14 15 H5 Z',d)+pa('M27 -5 C34 -3 38 3 38.6 10 L42 0 L30 -8 Z',l,.7))+L('M11.4 12.4 Q25 4.8 38.6 12.4',d,2.6)+L('M18 8.8 Q25 6.6 38.6 12.4',l,1.1,.8)+el(25,-5,1.7,1.4,d)
def hijab(c,o_='M25 7 C32.2 7 36.4 12 36.4 19 C36.4 27 31.2 33 25 33 C18.8 33 13.6 27 13.6 19 C13.6 12 17.8 7 25 7 Z',k=None):
    b,d,l,u=c
    p='M25 -1.4 C36 -1.4 41.8 6.6 41.2 18 C41 25 42.4 30 45.4 36 C47.4 41 45 45 41.4 47.6 Q33 53 24.4 52.6 Q14 52 8.4 47.4 C4.6 44.4 2.8 40.6 4.8 35.8 C7.6 30 9 25 8.8 18 C8.2 6.6 14 -1.4 25 -1.4 Z'
    s=shape(p,b,pa('M0 -6 H18 C10.6 6 10.4 24 13.8 32 C11 40 12 48 16 56 H0 Z',d)+pa('M36.4 25 C39 30 42 33 45.8 37.6 C40 46 26 49.6 9.4 46.4 L10.6 41.4 C22 43 32.4 38 36.4 25 Z',l,.75)+L('M14.6 37 C20 38.4 27 37 32.6 33 M31 2.6 C35.8 5.4 38 10 38.2 15.4',l,1)+L('M19 48.6 C28 49 37 46 43 40.6',d,1,.85))
    return s+L(o_,l,1.7)+shape(o_,k[0],pa('M8 0 H17.6 C14.8 9 14.8 25 20 35 H8 Z',k[1],.5)+el(31,12,6.6,4,k[2],0,.5)+pa('M10 3 H40 V15 C37 11.8 31 10.8 25 10.8 C19 10.8 13 11.8 10 15 Z',u[0])+pa('M10 3 H19 C16.6 7 15.6 9.4 15.2 12.4 L10 15 Z',u[1])+L('M13 13 C19 10.7 31 10.7 37 13',l,.7))
S,OX,OY=4.95,200-25*4.95,50
def onhead(s): return g(s,OX,OY,S)
# ---- bodies, in pixels ----
def limb(pts,c,w): # a sleeve through the points, square at its end
    d='M'+' L'.join(f'{f(x)} {f(y)}' for x,y in pts)
    return ci(*pts[0],w/2,c)+f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linejoin="round"/>'
def arm(pts,c,cd,cl,k,w=52,d=1,hand=True,wide=1.18,bare=None):
    """shoulder, elbow, wrist; a widening sleeve with a lighter cuff, then the hand. bare: how much of the forearm is uncovered"""
    (sx,sy),(ex,ey),(wx,wy)=pts; L_=math.hypot(wx-ex,wy-ey) or 1; ux,uy=(wx-ex)/L_,(wy-ey)/L_; nx,ny=-uy,ux
    s=''; col=c if d>0 else cd; sk=k[0] if d>0 else k[1]
    if hand: z=min(1,w/44); hx,hy=wx+ux*13*z,wy+uy*13*z; a=math.degrees(math.atan2(uy,ux))-90; s+=g(el(0,0,17,21,sk)+el(-d*13,-6,6.5,12,sk,d*22)+ln('M-5 19 V10 M4 19 V10',k[1] if d>0 else k[3],2.4),hx,hy,z,a)
    ax,ay=(wx,wy) if bare is None else (ex+ux*L_*bare,ey+uy*L_*bare)
    if bare is not None: s=f'<path d="M{f(ex)} {f(ey)} L{f(wx)} {f(wy)}" stroke="{sk}" stroke-width="{f(w*.6)}"/>'+s
    s+=limb([(sx,sy),(ex,ey)],col,w)+ci(ex,ey,w/2,col)
    h,H=w/2,w/2*wide; s+=pa(f'M{f(ex+nx*h)} {f(ey+ny*h)} L{f(ax+nx*H)} {f(ay+ny*H)} L{f(ax-nx*H)} {f(ay-ny*H)} L{f(ex-nx*h)} {f(ey-ny*h)} Z',col)
    q=min(13,w*.27); bx,by=ax-ux*q,ay-uy*q; s+=pa(f'M{f(bx+nx*(H+.5))} {f(by+ny*(H+.5))} L{f(ax+nx*(H+.5))} {f(ay+ny*(H+.5))} L{f(ax-nx*(H+.5))} {f(ay-ny*(H+.5))} L{f(bx-nx*(H+.5))} {f(by-ny*(H+.5))} Z',cl if d>0 else c)
    return s
def shoes(c=('#8A5A36','#6C4326','#A87449')):
    s=''
    for x,d in ((164,-1),(236,1)): s+=shape(f'M{x-32} 670 C{x-36} 648 {x-20} 632 {x} 632 C{x+20} 632 {x+36} 648 {x+32} 670 Q{x} 676 {x-32} 670 Z',c[0],pa(f'M{x-44} 620 H{x-10} Q{x-22} 648 {x-18} 680 H{x-44} Z',c[1])+el(x+12,646,11,6,c[2]))+rr(x-34,665,68,11,5.5,'#4F3423')
    return s
def neck(k): return pa('M176 196 H224 V246 Q200 262 176 246 Z',k[1])
BODY='M158 236 Q200 262 242 236 C272 238 288 252 291 284 C296 380 304 540 314 648 Q200 672 86 648 C96 540 104 380 109 284 C112 252 128 238 158 236 Z'
def robe(c,trim,inner=None,sash=None,pattern=''):
    """a long robe; inner: the lighter tunic seen between its two open edges; sash round the waist"""
    b,d,l=c; s=pa('M50 200 H148 C150 380 142 540 134 700 H50 Z',d)+ln('M262 430 C268 520 274 590 280 644 M160 440 C156 520 152 590 148 652',d,5.5,.6)
    if inner:
        i,id_,il=inner
        s+=pa('M172 226 H228 L238 420 L250 700 H150 L162 420 Z',i)+pa('M172 226 H190 L184 420 L178 700 H150 L162 420 Z',id_)+ln('M214 440 L220 640',id_,4.5,.7)
        s+=ln('M170 230 L161 420 L148 700',trim[1],11)+ln('M230 230 L239 420 L252 700',trim[0],11)
    s+=pattern+pa('M60 622 Q200 650 340 622 V640 Q200 668 60 640 Z',trim[0])+pa('M60 622 L142 636 L140 654 L60 640 Z',trim[1])
    if sash: s+=pa('M90 398 Q200 424 310 398 V430 Q200 456 90 430 Z',sash[0])+pa('M90 398 L154 409 L152 442 L90 430 Z',sash[1])+ln('M156 418 Q220 430 306 412',sash[1],3.5,.7)
    s=shape(BODY,b,s)
    if sash: s+=pa('M222 424 C226 460 224 490 232 520 L252 514 C246 484 244 456 240 420 Z',sash[0])+pa('M206 426 C202 456 206 478 204 500 L222 502 C224 478 222 452 226 424 Z',sash[1])+rr(208,410,30,28,10,sash[0])
    return s
def collar(c,cd): return ln('M160 238 Q200 266 240 238',c,11)+ln('M160 238 Q172 247 184 250',cd,11)
def shadow(): return ''
def man(k,headgear,beard_,brow,robe_,arms_front='',arms_back='',front='',look=0,m='open',age=0,feet=None,over=''):
    return shoes(*( [feet] if feet else []))+arms_back+robe_+neck(k)+front+onhead(head(k)+beard(*beard_)+nose(k)+eyes(look=look,sk=k,age=age)+brows(brow,1.15 if age else 1.05,look=look)+mouth(m)+headgear)+over+arms_front
# ---- small props ----
def feather(h,c=('#FFFFFF','#DDE5F0','#B9C6D9')): return pa(f'M0 0 C{-h*.2} {-h*.3} {-h*.2} {-h*.75} 0 {-h} C{h*.2} {-h*.75} {h*.2} {-h*.3} 0 0 Z',c[0])+pa(f'M0 0 C{-h*.2} {-h*.3} {-h*.2} {-h*.75} 0 {-h} Z',c[1])+ln(f'M0 {h*.16} V{-h*.86} M0 {-h*.3} L{h*.1} {-h*.44} M0 {-h*.5} L{h*.1} {-h*.64} M0 {-h*.4} L{-h*.1} {-h*.54}',c[2],h*.03)
def astrolabe(r):
    B_,D_,L_='#E9B547','#C48A28','#F9DB85'
    s=ci(0,-r*1.16,r*.17,D_)+ci(0,-r*1.16,r*.085,'#8A5F1A')+ci(0,0,r,D_)+ci(r*.05,-r*.05,r*.93,B_)+ci(0,0,r*.74,'#FBEBC0')+ln(f'M0 {-r*.74} V{r*.74} M{-r*.74} 0 H{r*.74}',D_,r*.05)
    s+=''.join(ln(f'M{f(math.cos(a)*r*.8)} {f(math.sin(a)*r*.8)} L{f(math.cos(a)*r*.9)} {f(math.sin(a)*r*.9)}','#8A5F1A',r*.045) for a in [i*math.pi/8 for i in range(16)])
    s+=f'<circle cx="{f(r*.1)}" cy="{f(-r*.12)}" r="{f(r*.42)}" fill="none" stroke="{B_}" stroke-width="{f(r*.12)}"/>'+f'<g transform="rotate(-38)">'+rr(-r*.8,-r*.06,r*1.6,r*.12,r*.06,D_)+'</g>'+ci(0,0,r*.11,'#8A5F1A')
    return s+ln(f'M{f(r*.3)} {f(-r*.9)} A{r*.95} {r*.95} 0 0 1 {f(r*.9)} {f(-r*.3)}',L_,r*.09)
def flask(h,liq=('#57C4B0','#3DA393')):
    return pa(f'M{-h*.1} {-h} H{h*.1} V{-h*.55} L{h*.38} {-h*.1} Q{h*.42} 0 {h*.3} 0 H{-h*.3} Q{-h*.42} 0 {-h*.38} {-h*.1} L{-h*.1} {-h*.55} Z','#E6F4F8',.92)+pa(f'M{-h*.21} {-h*.37} H{h*.21} L{h*.36} {-h*.1} Q{h*.38} {-h*.03} {h*.28} {-h*.03} H{-h*.28} Q{-h*.38} {-h*.03} {-h*.36} {-h*.1} Z',liq[0])+pa(f'M{-h*.21} {-h*.37} H{-h*.08} L{-h*.16} {-h*.03} H{-h*.28} Q{-h*.38} {-h*.03} {-h*.36} {-h*.1} Z',liq[1])+rr(-h*.15,-h*1.03,h*.3,h*.09,h*.04,'#C9E3EC')+ci(h*.08,-h*.22,h*.035,'#FFFFFF',.7)+ci(-h*.02,-h*.14,h*.025,'#FFFFFF',.7)+ln(f'M{h*.15} {-h*.46} L{h*.27} {-h*.24}','#FFFFFF',h*.045,.8)
def books(w): # a small stack, its middle at the bottom
    s=''; y=0
    for i,(c,d,k,dx) in enumerate((('#C9574A','#A8433A',1,0),('#4E8FCB','#3A74AC',.92,-3),('#F0B443','#D0922B',1.02,4),('#55A07E','#3E8263',.88,-1))):
        h=w*.19; ww=w*k; s+=rr(-ww/2+dx,y-h,ww,h,4,c)+rr(-ww/2+dx+ww*.1,y-h+h*.22,ww*.9,h*.56,2,'#FFF6E0')+rr(-ww/2+dx,y-h,ww*.16,h,4,d)+ln(f'M{f(-ww*.3+dx)} {f(y-h*.5)} H{f(ww*.44+dx)}','#E3D3AE',1.6); y-=h
    return s
def P_haytham():
    k=SK['tan']; c=('#A9714B','#8A5636','#C28C63'); t=('#F3D9A4','#D9B878')
    lens=ln('M0 0 L-16 92','#7A4E2E',10)+f'<circle cx="0" cy="-27" r="28" fill="#BFE6F5" fill-opacity=".5" stroke="#D9A036" stroke-width="8"/>'+ln('M10 -44 A20 20 0 0 1 18 -28','#FFFFFF',5,.9)
    return man(k,turban(('#FBF8F1','#DCD6CA','#FFFFFF')),('short','grey'),'#8E8C90',robe(c,t,('#F6E7C8','#E2CDA2','#FFF4DC'),('#5F8E86','#47736C')),arms_back=arm([(132,268),(104,344),(98,420)],c[0],c[1],c[2],k,d=-1),front=collar('#F6E7C8','#E2CDA2'),
        arms_front=g(lens,229,176,1.05,0)+arm([(268,270),(318,338),(236,282)],c[0],c[1],c[2],k,w=50),age=1,m='smile')
def P_jazari():
    k=SK['olive']; c=('#5FA069','#457F50','#82BD88'); T_=('#7B5B45','#61442F','#94725A')
    s=''.join(shape(f'M{x-32} 520 H{x+32} L{x+26} 650 Q{x} 656 {x-26} 650 Z',T_[0] if d>0 else T_[1]) for x,d in ((164,-1),(236,1)))
    b='M158 236 Q200 262 242 236 C272 238 288 252 291 284 C294 360 300 460 306 556 Q200 580 94 556 C100 460 106 360 109 284 C112 252 128 238 158 236 Z'
    s+=shape(b,c[0],pa('M50 200 H148 C150 360 146 460 140 600 H50 Z',c[1])+pa('M60 532 Q200 560 340 532 V548 Q200 576 60 548 Z','#F0CF8A')+pa('M60 532 L144 546 L142 562 L60 548 Z','#D3AC60')+ln('M262 440 C266 480 270 520 272 548 M168 440 C166 480 164 516 162 550',c[1],5,.6)+pa('M182 230 H218 V330 Q200 340 182 330 Z','#F0CF8A')+pa('M182 230 H192 V334 L182 330 Z','#D3AC60'))
    s+=pa('M104 396 Q200 420 296 396 L298 426 Q200 452 102 426 Z','#8A5A36')+pa('M104 396 L152 406 L151 440 L102 426 Z','#6C4326')+rr(184,404,34,34,7,'#E9B547')+rr(192,412,18,18,4,'#8A5A36')
    wr=pa('M-7 -14 H7 V58 A19 19 0 1 1 -7 58 Z','#A9B4C2')+ci(0,74,9,'#5FA069')+pa('M-16 -18 C-22 -36 -10 -46 -6 -44 V-28 H6 V-44 C10 -46 22 -36 16 -18 Q0 -6 -16 -18 Z','#C3CCD8')
    s+=g(wr,258,418,1,-8)+rr(243,410,32,16,5,'#6C4326')
    gear=''.join(g(rr(-7,-39,14,18,3,'#D79A34'),0,0,1,i*45) for i in range(8))+ci(0,0,30,'#D79A34')+ci(1.5,-1.5,27,'#EFBC52')+ci(0,0,10,'#8A5F1A')
    return man(k,turban(('#E9CE9A','#CBA96C','#F7E4BD'),cap=('#B5533F','#96402F')),('round','brown'),'#5E3A22',s,arms_back=arm([(132,268),(98,340),(92,424)],c[0],c[1],c[2],k,d=-1,bare=.42,w=54),front=collar('#F0CF8A','#D3AC60'),
        over=g(gear,338,300,1.12),arms_front=arm([(268,270),(300,366),(330,352)],c[0],c[1],c[2],k,w=52,bare=.25),feet=('#8A5A36','#6C4326','#A87449')) 
def P_firnas():
    k=SK['tan']; c=('#EDB24A','#CD8F2C','#F8CE7C'); t=('#C9574A','#A8433A')
    pk=lambda x,d: g(feather(66),x-10,452,1,-14)+g(feather(58,('#BFE0F4','#94C3E0','#6C9FC2')),x+9,452,1,14)+rr(x-27,440,54,52,9,'#B8762A' if d>0 else '#9E6120')+rr(x-27,440,54,13,6,t[0] if d>0 else t[1])
    r=robe(c,t,pattern=ln('M200 262 V400','#CD8F2C',5)+''.join(ci(200,y,6,'#C9574A') for y in (290,330,370)))
    return man(k,cap(('#D8574A','#B23F38','#EC8577')),('long','white'),'#E9E5E0',r+pk(148,-1)+pk(252,1),arms_back=arm([(132,268),(96,344),(84,420)],c[0],c[1],c[2],k,d=-1),front=collar('#C9574A','#A8433A'),
        arms_front=g(feather(150),332,204,1,16)+arm([(268,270),(326,318),(334,234)],c[0],c[1],c[2],k,w=50),age=1)
def lady(k,c,hj,arms,extra='',brow='#4B3327',front=''):
    b,d,l=c; s=shoes(('#7C5468','#614050','#A07488'))
    fl=lambda x,y,r=6: ''.join(ci(x+r*math.cos(a*1.2566),y+r*math.sin(a*1.2566),r*.62,l) for a in range(5))+ci(x,y,r*.5,'#FFE3A3')
    s+=shape(BODY,b,pa('M50 200 H148 C150 380 142 540 134 700 H50 Z',d)+ln('M250 440 C258 520 264 590 270 650 M170 450 C166 520 162 590 158 654',d,5.5,.6)+''.join(fl(x,y) for x,y in ((200,470),(236,520),(186,550),(278,560),(222,594),(130,500),(116,580),(168,604),(286,470)))+pa('M60 618 Q200 646 340 618 V636 Q200 664 60 636 Z',l)+pa('M60 618 L142 632 L140 650 L60 636 Z',b))
    s+=extra+arms+onhead(hijab(hj,k=k)+nose(k)+eyes(brow,sk=k,cheek='#EE8A86')+''.join(L(f'M{25+q*5.4+q*1.7} 18.6 l{q*1.1} -.7',INK,.55) for q in (-1,1))+brows(brow,.8)+mouth('open'))
    return s
def P_fatima():
    k=SK['light']; c=('#D9798C','#BC5A70','#EFA5B2')
    a=arm([(132,284),(104,376),(158,410)],c[0],c[1],c[2],k,d=-1,w=50)+g(books(116),200,424)+arm([(268,284),(296,376),(244,412)],c[0],c[1],c[2],k,w=50)
    return lady(k,c,('#93CDA0','#6FAE80','#B9E2C0',('#5E9A70','#4B835C')),a)
def P_mariam():
    k=SK['tan']; c=('#9C7CCB','#7D5DAE','#C2A9E4')
    a=arm([(132,284),(104,376),(152,414)],c[0],c[1],c[2],k,d=-1,w=50)+g(astrolabe(52),202,404)+arm([(268,284),(296,376),(252,416)],c[0],c[1],c[2],k,w=50)
    return lady(k,c,('#3C5BAE','#2B4488','#6B87D0',('#2B4488','#213670')),a)
def P_battuta():
    k=SK['brown']; c=('#6C8BA8','#527089','#91ADC6'); t=('#F0CF8A','#D3AC60')
    r=robe(('#EAD7B0','#CFB787','#F6EACD'),t,sash=('#B5533F','#96402F'))
    # the cloak, open over the robe
    ck=shape('M156 234 C120 238 104 254 100 288 C94 400 82 520 70 616 Q104 634 140 634 C150 500 160 380 176 252 Z',c[1],ln('M118 300 C112 420 104 530 96 624',c[0],6,.5))+shape('M244 234 C280 238 296 254 300 288 C306 400 318 520 330 616 Q296 634 260 634 C250 500 240 380 224 252 Z',c[0],ln('M284 300 C290 420 298 530 306 624',c[2],6,.7)+ln('M262 330 C266 440 274 540 282 630',c[1],5,.6))
    ck+=ln('M176 252 C160 380 150 500 140 634',t[1],7)+ln('M224 252 C240 380 250 500 260 634',t[0],7)+ln('M176 252 Q200 268 224 252','#E9B547',6)+ci(200,262,9,'#E9B547')
    m=g(rr(-104,-21,208,42,19,'#F3E1B8')+rr(-104,-21,208,14,7,'#FBF1D8')+ci(-86,0,20,'#E0C48C')+ci(-86,0,11,'#C9A562')+ci(-86,0,4.5,'#F3E1B8')+rr(-52,-22,16,44,4,'#C9574A')+rr(78,-21,8,42,3,'#E0C48C'),288,366,1,-16)
    st=ln('M66 300 L56 668','#8A5A36',12)+ln('M64 380 L60 520','#A87449',4,.8)
    return man(k,turban(('#E8CFA0','#C9AC74','#F7E6C2')),('short','black'),'#33292B',r,arms_back='',front=collar('#EAD7B0','#CFB787'),
        over=ck+m,arms_front=st+arm([(130,270),(92,344),(70,396)],c[0],c[1],c[2],k,d=-1,w=54)+arm([(270,270),(326,360),(268,412)],c[0],c[1],c[2],k,w=54))
def P_khwarizmi():
    k=SK['olive']; c=('#8F78C4','#715AA6','#B3A0DC'); t=('#F0CF8A','#D3AC60'); w_='#EAF1EE'
    sl=rr(-72,-54,144,108,12,'#A56B3D')+rr(-72,-54,144,20,10,'#BE8451')+rr(-60,-43,120,86,6,'#3D5552')+rr(-60,-43,34,86,6,'#334946')
    sl+=''.join(f'<rect x="{x}" y="{y}" width="{a}" height="{b}" fill="none" stroke="{w_}" stroke-width="4" rx="2"/>' for x,y,a,b in ((-46,-29,34,34),(-12,-29,16,34),(-46,5,34,16)))+pa('M22 14 L40 -20 L52 14 Z','none').replace('fill="none"',f'fill="none" stroke="{w_}" stroke-width="4" stroke-linejoin="round"')+''.join(ci(x,28,3.6,w_) for x in (22,34,46))
    return man(k,turban(('#4E86D8','#3767B4','#82AEEE')),('round','dark'),'#3E2C25',robe(c,t,('#EFE3F7','#D5C3E6','#FFF'),('#E9B547','#CB9330')),front=collar('#EFE3F7','#D5C3E6'),
        arms_front=arm([(132,270),(100,360),(116,402)],c[0],c[1],c[2],k,d=-1,hand=False)+arm([(268,270),(300,360),(284,402)],c[0],c[1],c[2],k,hand=False)+g(sl,200,372)+''.join(el(200+d*70,398,13,17,k[0] if d>0 else k[1])+''.join(ln(f'M{200+d*62-7} {391+i*9} h14',k[1] if d>0 else k[3],2.2) for i in range(0)) for d in (-1,1)))
def P_jabir():
    k=SK['brown']; c=('#8D7A62','#6F5E49','#AC9A81'); t=('#C9574A','#A8433A')
    ap=pa('M160 268 H240 L246 380 C262 390 268 402 270 420 L278 596 Q200 616 122 596 L130 420 C132 402 138 390 154 380 Z','#FBF7EC')+clip('M160 268 H240 L246 380 C262 390 268 402 270 420 L278 596 Q200 616 122 596 L130 420 C132 402 138 390 154 380 Z',pa('M100 250 H172 C168 400 160 500 156 620 H100 Z','#DDD6C6')+ln('M236 440 L242 590 M186 450 L182 596','#DDD6C6',5)+rr(206,470,58,50,8,'#EFE8D8')+ln('M206 474 H264','#D3CBB8',5))
    ap+=ln('M164 274 L172 232 M236 274 L228 232','#FBF7EC',11)+ln('M130 408 Q200 428 270 408','#C9574A',9)+ln('M130 408 L156 414','#A8433A',9)
    return man(k,turban(('#FBF8F1','#DCD6CA','#FFFFFF'),cap=('#5F8E86','#47736C')),('short','black'),'#33292B',robe(c,t)+ap,arms_back=arm([(132,268),(100,344),(94,424)],c[0],c[1],c[2],k,d=-1),front=collar(c[2],c[0]),
        arms_front=g(flask(142),332,322)+arm([(268,270),(304,378),(326,346)],c[0],c[1],c[2],k,w=50))
def P_razi():
    k=SK['light']; c=('#5F9DB0','#467F92','#8CC0CF'); t=('#FBF1DC','#DDCBA6')
    bag=ln('M-26 -58 C-26 -98 26 -98 26 -58','#6C4326',9)+rr(-52,-62,104,78,16,'#A56B3D')+rr(-52,-62,34,78,14,'#85522B')+rr(-52,-62,104,28,13,'#C18750')+rr(-9,-44,18,20,5,'#E9B547')+leafp(26,10,'#8CC98B',-24,24,10)+leafp(26,10,'#6BB06C',24,24,10)
    return man(k,turban(('#F3E4BE','#D3BF90','#FFF6DE')),('round','grey'),'#8E8C90',robe(c,t,('#FBF1DC','#E4D4AE','#FFF'),('#D98A5E','#B9683F')),arms_back=arm([(132,268),(102,344),(96,424)],c[0],c[1],c[2],k,d=-1)+g(bag,328,528)+arm([(268,268),(300,344),(308,422)],c[0],c[1],c[2],k),front=collar('#FBF1DC','#DDCBA6'),age=1,m='smile')
def P_sina():
    k=SK['tan']; c=('#4C8F7C','#36715F','#74B3A0'); t=('#E9B547','#CB9330')
    bk=pa('M0 -8 C-30 -30 -62 -30 -84 -20 V46 C-62 36 -30 36 0 58 C30 36 62 36 84 46 V-20 C62 -30 30 -30 0 -8 Z','#9C4A3C')+pa('M0 -14 C-28 -34 -56 -34 -76 -26 V36 C-56 28 -28 28 0 48 Z','#F3E6C6')+pa('M0 -14 C28 -34 56 -34 76 -26 V36 C56 28 28 28 0 48 Z','#FFF8E6')+ln('M0 -14 V48','#D9C595',4)
    bk+=ln('M-62 -14 C-44 -18 -28 -14 -14 -6 M-62 0 C-44 -4 -28 0 -14 8 M-62 14 C-44 10 -28 14 -14 22','#CDBB90',3.4)+leafp(34,12,'#6BB06C',0,42,18)+leafp(22,8,'#8CC98B',46,42,12)+leafp(22,8,'#8CC98B',-46,42,12)
    return man(k,turban(('#FBF8F1','#DCD6CA','#FFFFFF'),k=1.16),('point','dark'),'#3E2C25',robe(c,t,('#F6E7C8','#E2CDA2','#FFF')),front=collar('#F6E7C8','#E2CDA2'),
        arms_front=arm([(132,270),(98,360),(118,402)],c[0],c[1],c[2],k,d=-1,hand=False)+arm([(268,270),(302,360),(282,402)],c[0],c[1],c[2],k,hand=False)+g(bk,200,380)+''.join(el(200+d*78,408,13,16,k[0] if d>0 else k[1]) for d in (-1,1)))
def P_tusi():
    k=SK['light']; c=('#A08560','#806848','#BFA57F'); t=('#4E86D8','#3767B4')
    pt=ln('M0 0 V-34',k[0],12)
    a=pa('M0 0','none')+arm([(268,268),(330,250),(344,164)],c[0],c[1],c[2],k,w=50)+ln('M345 138 L347 104',k[0],12)+ln('M337 142 L336 130',k[0],11)
    st=''.join(star8(x,y,r,'#F6C445') for x,y,r in ((352,58,17),(312,38,9),(384,92,8)))
    return man(k,turban(('#4E86D8','#3767B4','#82AEEE'),cap=('#E9B547','#CB9330')),('long','grey'),'#8E8C90',robe(c,t,('#E4ECF8','#C3D1E6','#FFF'),('#4E86D8','#3767B4')),arms_back=arm([(132,268),(100,344),(94,424)],c[0],c[1],c[2],k,d=-1),front=collar('#E4ECF8','#C3D1E6'),arms_front=st+a,look=.5,age=1)
# ---- townsfolk: seen from behind and walking to the right, so no face shows ----
def folk(kind):
    k=SK[('tan','olive','brown')[kind]]; c=(('#6E9FDC','#4F7FC0','#97BDEB'),('#E08A63','#C06B45','#F0AC8B'),('#74B77C','#549A5F','#9BD0A0'))[kind]; X=150
    s=''
    for x,y,rot,q in ((112,640,16,1),(196,650,-4,0)): s+=g(shape('M-30 26 V-6 Q-30 -22 -8 -22 C16 -20 44 0 46 26 Z',('#8A5A36','#6C4326')[q],'')+rr(-32,20,80,10,5,'#4F3423'),x,y,1,rot)
    if kind==0: s+=g(books(104),236,452,1,-8)
    b='M112 262 Q150 246 190 262 C216 270 228 292 232 322 C238 420 250 540 262 632 Q160 664 44 632 C58 540 70 420 74 322 C78 292 88 270 112 262 Z'
    s+=shape(b,c[0],pa('M0 200 H116 C108 360 96 520 88 700 H0 Z',c[1])+ln('M150 440 C148 510 144 580 140 640 M200 440 C206 510 212 570 220 630',c[1],8,.6)+pa('M20 604 Q160 640 290 604 V626 Q160 660 20 626 Z',('#F0CF8A','#FBE3C4','#F0CF8A')[kind])+(pa('M60 424 Q150 446 250 424 V452 Q150 476 60 452 Z',('#F0CF8A','','#8A5A36')[kind]) if kind!=1 else ''))
    if kind==1: # a basket of bread on her arm
        s+=arm([(200,306),(254,372),(240,424)],c[0],c[1],c[2],k,w=52)+ln('M196 486 C196 420 276 420 276 486','#8A5A36',10)+el(214,470,24,17,'#E9B067')+el(248,466,26,19,'#D9974B')+pa('M182 474 H290 L276 540 Q236 552 196 540 Z','#C08A50')+pa('M182 474 H216 L218 546 L196 540 Z','#A26F3A')+rr(178,468,116,16,8,'#D9A868')
    if kind==2: s+=g(''.join((pa('M196 190 C160 150 170 96 214 86 H250 C294 96 300 150 268 190 Q232 206 196 190 Z','#D98A5E')+pa('M196 190 C160 150 170 96 214 86 H226 C196 110 196 160 214 196 Z','#B9683F')+rr(208,66,50,26,9,'#E8A67F')+ln('M262 104 C300 104 300 150 276 162','#B9683F',10),)),34,16,.93)
    hx,hy=150,176
    if kind!=1:
        s+=pa(f'M118 210 H184 V268 Q150 284 118 268 Z',k[1])+el(hx+12,hy,76,80,k[0])+pa(f'M{hx+42} {hy+40} C{hx+10} {hy+84} {hx-60} {hy+80} {hx-72} {hy-6} V{hy-50} H{hx+40} C{hx+34} {hy-10} {hx+40} {hy+14} {hx+42} {hy+40} Z','#3E2C25')+el(hx+50,hy+10,13,19,k[1])
        t=(('#FBF8F1','#DCD6CA','#FFFFFF'),0,('#E9CE9A','#CBA96C','#F7E4BD'))[kind]
        s+=shape(f'M{hx-86} {hy+6} C{hx-110} {hy-60} {hx-56} {hy-128} {hx+8} {hy-126} C{hx+76} {hy-126} {hx+112} {hy-66} {hx+92} {hy-8} C{hx+40} {hy+14} {hx-30} {hy+22} {hx-86} {hy+6} Z',t[0],pa(f'M0 0 H{hx-34} C{hx-70} {hy-80} {hx-70} {hy-20} {hx-50} {hy+40} H0 Z',t[1])+ln(f'M{hx-90} {hy-40} C{hx-30} {hy-60} {hx+30} {hy-80} {hx+70} {hy-116} M{hx-60} {hy+6} C{hx} {hy-10} {hx+60} {hy-34} {hx+96} {hy-60}',t[1],8))
        if kind==0: s+=pa('M96 184 C80 220 86 270 98 306 L126 300 C116 260 116 220 124 190 Z',t[1])
    else:
        h=('#F6E3BF','#DCC190','#FFF4DC'); s+=el(hx+40,hy-2,45,46,k[0])
        s+=shape('M150 58 C206 58 236 92 232 130 C206 138 196 160 200 196 C206 226 232 250 246 290 C250 330 200 356 146 354 C92 352 52 330 60 288 C72 250 74 220 70 170 C66 100 100 58 150 58 Z',h[0],pa('M0 0 H130 C92 90 96 200 80 260 C78 310 96 340 120 370 H0 Z',h[1])+ln('M118 268 C160 282 206 276 236 254 M126 310 C160 320 206 314 238 296',h[1],8)+ln('M176 80 C200 92 212 110 214 128',h[2],8))
    # the near arm
    s+=(arm([(96,310),(76,400),(110,476)],c[0],c[1],c[2],k,d=-1,w=56) if kind!=2 else arm([(96,310),(70,400),(92,480)],c[0],c[1],c[2],k,d=-1,w=56)+arm([(212,310),(272,262),(262,206)],c[0],c[1],c[2],k,w=52))
    return s
def traveller(): # a small Ibn Battuta on his way, for the map
    k=SK['brown']; c=('#6C8BA8','#527089','#91ADC6')
    s=''.join(g(shape('M-15 12 V-4 Q-15 -11 -4 -11 C8 -10 21 0 22 12 Z',q,'')+rr(-16,9,39,6,3,'#4F3423'),x,y,1,r) for x,y,r,q in ((78,242,8,'#6C4326'),(112,245,-4,'#8A5A36')))
    s+=ln('M160 96 L170 250','#8A5A36',7)
    s+=g(ci(0,0,24,'#C9574A')+el(-9,4,14,19,'#A8433A',0,.8)+pa('M-6 -20 L-20 -34 L-2 -28 L10 -38 L8 -20 Z','#D8705F'),36,150)
    b='M72 124 H128 C140 126 146 138 148 152 L160 232 Q100 248 40 232 L52 152 C54 138 60 126 72 124 Z'
    s+=shape(b,c[0],pa('M20 110 H70 L56 260 H20 Z',c[1])+pa('M84 120 H116 L124 250 H72 Z','#EAD7B0')+pa('M84 120 H94 L84 250 H72 Z','#CFB787')+ln('M84 122 L72 246','#D3AC60',5)+ln('M116 122 L126 246','#F0CF8A',5)+pa('M78 176 H122 V188 H76 Z','#B5533F')+pa('M20 220 Q100 240 180 220 V232 Q100 252 20 232 Z',c[2],.8))
    s+=arm([(134,144),(152,172),(162,168)],c[0],c[1],c[2],k,w=26).replace('','')+arm([(66,144),(46,176),(40,166)],c[0],c[1],c[2],k,d=-1,w=26)
    return s+g(head(k)+beard('short','black')+nose(k)+eyes(sk=k)+brows('#33292B')+mouth('open')+turban(('#E8CFA0','#C9AC74','#F7E6C2')),100-25*3.5,26,3.5)
# ---- patients: children who feel poorly, on a soft tile ----
HAIR=dict(d=('#4B3327','#372419','#6E4C39'),b=('#33292B','#221A1D','#54464A'))
def boyhair(c,messy=False):
    h='M10.9 20.6 C8.6 9.6 15 1.6 25.6 1.8 C36 2 41.4 9.4 39.1 20.6 C38.3 18.6 38 16 36.6 13.6 C33 14.4 30.6 13 29.4 11.2 C28 13.6 23.6 14.6 20 13.4 C17 12.6 14.4 13.6 13.2 15.6 C12.2 17.2 12 19 10.9 20.6 Z'
    s=shape(h,c[0],pa('M6 0 H18 C13 6 11.6 12 11.4 22 H6 Z',c[1])+L('M27 4.4 C32 4.8 35.6 7.4 36.8 11 M23 5.2 C27.6 6 30.6 8 31.6 10',c[2],1.1))
    if messy: s+=pa('M20 3 C18 .4 19 -2.4 21.4 -3.4 C21 -1.6 22 -.6 23.4 -.2 C23.6 -2.6 25.4 -4.4 28 -4.4 C26.8 -3 27 -1.4 28.4 -.6 C30 -2 32 -2.2 33.6 -1.2 C31.8 -.4 31.4 1 32 3 Z',c[0])
    return s
def patient(n):
    bg=(('#D9DEF6','#C7CEEE'),('#FBDFD0','#F5CBB6'),('#F7EBC4','#EEDCA2'),('#D5EDE0','#BFE0CF'))[n-1]
    s=ci(150,190,150,bg[1],.55); H=lambda x,y,k,t,rot=0: f'<g transform="rotate({rot} {f(x+25*k)} {f(y+30*k)})">'+g(t,x,y,k)+'</g>'
    if n==1: # very sleepy: a big yawn and shut eyes
        k=SK['tan']; c=('#7FA6EE','#5B86DB','#A7C3F5')
        s+=shape('M66 320 C66 258 92 236 124 232 H176 C208 236 234 258 234 320 Z',c[0],pa('M40 220 H116 C104 260 104 290 106 330 H40 Z',c[1])+''.join(star8(x,y,7,'#FFF3D6') for x,y in ((150,284),(194,268),(110,276),(210,300),(82,300))))+pa('M128 180 H172 V240 Q150 256 128 240 Z',k[1])+ln('M122 236 Q150 262 178 236',c[2],8)
        s+=H(27,53,4.9,head(k)+nose(k)+eyes(lid='shut',sk=k)+brows(HAIR['d'][1],1.05,'worry')+mouth('yawn')+boyhair(HAIR['d'],True),-5)
        s+=ci(236,96,8,'#FFFFFF',.9)+ci(250,72,12,'#FFFFFF',.9)+cloud(248,40,.34)+star8(248,34,9,'#F6C445')
    if n==2: # tummy ache: both hands on the tummy
        k=SK['olive']; c=('#8CC98B','#66AB6B','#B2DEB0'); h=('#F7A8BB','#E4859F','#FBCBD6',('#E88BA4','#CF6C88'))
        s+=shape('M78 330 C72 270 84 190 112 172 H188 C216 190 228 270 222 330 Z',c[0],pa('M50 160 H126 C116 220 112 280 114 340 H50 Z',c[1])+''.join(ci(x,y,4,c[2]) for x,y in ((190,206),(150,196),(206,270),(196,300),(110,206))))
        s+=arm([(96,200),(62,246),(122,262)],c[0],c[1],c[2],k,d=-1,w=36)+arm([(204,200),(238,246),(178,262)],c[0],c[1],c[2],k,w=36)
        s+=ln('M52 214 l-14 -8 l4 -14 l-14 -8 M248 214 l14 -8 l-4 -14 l14 -8','#E0574A',6)
        s+=g(hijab(h,k=k)+nose(k)+eyes(sk=k)+brows(HAIR['d'][1],1,'worry')+mouth('sad'),150-25*3.5,14,3.5)
    if n==3: # feeling tired: the head on one hand at the table
        k=SK['brown']; c=('#EE9A5E','#D27A3E','#F7BA8B')
        s+=shape('M70 320 C70 250 96 222 126 218 H174 C206 222 232 250 232 320 Z',c[0],pa('M40 200 H118 C106 240 104 280 106 330 H40 Z',c[1])+pa('M40 262 H260 V280 H40 Z','#FFF3D6',.85))
        s+=pa('M126 176 H172 V236 Q150 250 126 236 Z',k[1])+H(22,56,4.9,head(k)+nose(k)+eyes(lid='half',sk=k)+brows(HAIR['b'][1],1.05,'worry')+L('M22.6 27.8 Q25 27 27.6 27.8','#7E352F',.95)+boyhair(HAIR['b']),-13)
        s+=rr(-10,268,320,60,0,'#C99A66')+rr(-10,268,320,10,0,'#DDB283')+arm([(228,300),(236,262),(214,214)],c[0],c[1],c[2],k,w=40)+pa('M58 300 C58 278 90 276 150 276 V300 Z',c[1])+el(158,286,18,13,k[0])
        s+=pa('M238 92 C230 106 230 116 238 116 C246 116 246 106 238 92 Z','#7CC4EE')
    if n==4: # a stuffy head: a red nose, a scarf and a tissue
        k=SK['light']; c=('#9C7CCB','#7D5DAE','#C2A9E4')
        s+=shape('M66 320 C66 258 92 236 124 232 H176 C208 236 234 258 234 320 Z',c[0],pa('M40 220 H116 C104 260 104 290 106 330 H40 Z',c[1]))
        s+=pa('M128 176 H172 V244 H128 Z',k[1])+H(27,49,4.9,head(k)+el(25,23.6,2.9,2,'#F0776C',0,.85)+el(25.6,23,1,.6,'#FFFFFF',0,.6)+eyes(lid='half',sk=k,cheek='#F0776C')+brows(HAIR['d'][1],1.05,'worry')+mouth('sad',.8)+boyhair(HAIR['d']),4)
        s+=pa('M96 222 Q150 256 204 220 C214 232 212 250 200 258 Q150 282 100 258 C88 250 86 234 96 222 Z','#F0B443')+pa('M96 222 Q108 232 122 238 L118 266 L100 258 C88 250 86 234 96 222 Z','#D0922B')+ln('M140 244 L138 270 M164 243 L166 269 M186 234 L192 258','#FBE3A8',6)+pa('M108 254 L140 266 L128 316 L92 306 Z','#F0B443')+pa('M108 254 L118 258 L104 310 L92 306 Z','#D0922B')
        s+=arm([(226,300),(238,274),(228,246)],c[0],c[1],c[2],k,w=40)+pa('M196 226 C194 206 206 208 212 196 C220 206 232 196 238 208 C250 210 246 226 252 236 C238 244 214 246 196 226 Z','#FFFFFF')+ln('M214 208 L218 232 M232 212 L228 232','#D5E3EE',4)
        s+=ln('M238 74 c14 -10 26 4 14 12 c-10 7 -20 -6 -8 -12 M42 96 c-12 -10 -24 2 -14 11 c9 7 19 -4 9 -11','#6FB79A',5)
    return rr(0,0,300,300,44,bg[0])+'<clipPath id="pt%d"><rect width="300" height="300" rx="44"/></clipPath><g clip-path="url(#pt%d)">'%(n,n)+s+'</g>'
CH=dict(ibn_al_haytham=P_haytham,al_jazari=P_jazari,abbas_ibn_firnas=P_firnas,fatima_al_fihri=P_fatima,ibn_battuta=P_battuta,al_khwarizmi=P_khwarizmi,jabir_ibn_hayyan=P_jabir,al_razi=P_razi,ibn_sina=P_sina,al_tusi=P_tusi,mariam_al_astrulabiya=P_mariam)
SZ={}
def W(n,s,w,h): write(n,s,w,h); SZ[n]=(w,h)
if __name__=='__main__':
    for n,fn in CH.items(): W('char_'+n,fn(),400,680)
    for i in (0,1,2): W(f'townsfolk_{i+1}',g(folk(i),1,-3,260/688),120,260)
    W('traveller',g(traveller(),1,-2,.99),200,260)
    for i in (1,2,3,4): W(f'patient_{i}',patient(i),300,300)
    json.dump(SZ,open('size.json','w'))
