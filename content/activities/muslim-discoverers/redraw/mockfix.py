# the five games with the pieces tied to the pictures: before (left) and after (right)
exec(open('mock3.py').read().split("GAMES=(")[0]); exec('def panel'+open('mock3.py').read().split('def panel')[1].split('\ndef page')[0])
def fit(pw,ph,W,H): s=min(W/pw,H/ph); return pw*s,ph*s
def pin2(g):
    w,h=g.w,g.h; bw,bh=fit(600,512,.48*w,.6*h); L=.68*w-bw/2; b=L+.02*bw; a=.22*w
    g.sv(f'<circle cx="{a}" cy="{.55*h}" r="{.31*h}" fill="#FFF3B0"/>'); g.im('palm_tree',a,.55*h,.4*w,.45*h); g.im('pinhole_box',.68*w,.55*h,bw,bh); g.im('palm_tree',L+.667*bw,.55*h,.3*h,.3*h,180)
    k=(L+.958*bw-b)/(b-a); D=lambda y:.55*h-y
    def R(y): d=D(y); kk=min(k,.28*h/abs(d)); return f'M{a} {y} L{b} {.55*h} L{b+(b-a)*kk} {.55*h+d*kk}'
    p=max(min(.045*w,.12*bw),20)
    g.sv(f'<path d="{R(.325*h)} {R(.775*h)}" fill="none" stroke="#FFD43B" stroke-width="2"/><rect x="{b-3}" y="{.55*h-bh/2}" width="6" height="{bh}" rx="3" fill="{INK}" opacity=".3"/><rect x="{b-p/2}" y="{.49*h}" width="{p}" height="{.12*h}" rx="6" fill="{INK}"/><circle cx="{b}" cy="{.55*h}" r="4" fill="#fff"/>')
def build2(g):
    w,h=g.w,g.h; fw,fh=fit(800,900,.62*w,.78*h); fx,fy=.5*w-fw/2,.48*h-fh/2; g.im('library_frame',.5*w,.48*h,fw,fh)
    for s,n,c,per in ((0,'brick',8,4),(1,'book',6,3)):
        b=(.5,.92) if s==0 else (.08,.5); cw=.9*fw/per; ch=(b[1]-b[0])*fh/2
        for j in range(c):
            r,k=divmod(j,per); y=fy+b[0]*fh+((b[1]-b[0])*fh-(r+1)*ch if s==0 else r*ch); g.im(n,fx+.05*fw+(k+.5)*cw,y+ch/2,cw*.92,ch*.92)
    for q in range(2): g.im('book',.86*w+4*q,.82*h-6*q,.12*w,.13*h)
def bal2(g):
    o=g.im; g.im=lambda n,cx,cy,W,H,**k:o(n,cx,g.h-.31*g.h,W,.62*g.h,**k); balance(g); g.im=o
def dis2(g):
    w,h=g.w,g.h; fw,fh=fit(400,520,.25*w,.4*h); L,T=.22*w-fw/2,.55*h-fh/2; n=(L+.9*fw,T+.088*fh)
    jh=min(.3*h,.28*w); jw=jh*300/420; jx,jy=.8*w,.7*h; e=(jx,jy-jh/2-.04*h); th=(e[1]-n[1])/.6
    g.im('cooling_tube',(n[0]+e[0])/2,(n[1]+e[1])/2,e[0]-n[0],th,fit='fill'); g.im('jar',jx,jy,jw,jh); gh=jh*.72; g.sv(f'<rect x="{jx-jw*.35}" y="{jy-jh*.3+gh*.4}" width="{jw*.7}" height="{gh*.6}" rx="6" fill="#8FD3F4" opacity=".7"/>')
    g.im('burner',.22*w,.82*h,.2*w,.2*h); g.im('flask_muddy',.22*w,.55*h,fw,fh)
    fx,fb,q,H=.22*w,.765*h,min(.05*w,.23*fw),.09*h; t=f'<path d="M{fx} {fb-H} Q{fx+q*.6} {fb-H*.45} {fx+q/2} {fb-q/2} A{q/2} {q/2} 0 0 1 {fx-q/2} {fb-q/2} Q{fx-q*.6} {fb-H*.45} {fx} {fb-H} Z" fill="#FF9A2E"/>'
    for k in range(6): u=k/6; t+=f'<circle cx="{fx+math.sin(k*1.7)*.16*fw}" cy="{.69*h-u*.22*h}" r="{min(3+k%3,.06*fw)}" fill="none" stroke="#fff" stroke-width="2"/>'
    for k in range(4): u=k/4+.1; r=.025*h*(.6+.6*u); t+=f'<circle cx="{n[0]+(e[0]-n[0])*u}" cy="{n[1]+(e[1]-n[1])*u}" r="{r}" fill="#fff" opacity=".8"/>'
    g.sv(t+f'<ellipse cx="{e[0]}" cy="{e[1]+.05*h}" rx="4" ry="5" fill="#4FB3E8"/>')
def gli2(g):
    w,h=g.w,g.h; u=min(w,1.6*h); hw,hh=fit(700,520,.45*w,.45*h); g.im('hill',hw/2,h-hh/2,hw,hh); X=hw*342/700
    def gl(x,y,rot,tail):
        g.o+=f'<div style="position:absolute;left:{x}px;top:{y}px;transform:rotate({rot}deg)">'
        if tail: g.im('glider_tail',-.14*u,.025*h,.1*u,.1*h)
        g.im('glider_body',0,0,.24*u,.096*u); g.im('glider_wing_left',-.09*u,-.035*h,.2*u,.13*h); g.im('glider_wing_right',.09*u,-.035*h,.2*u,.13*h); g.o+='</div>'
    gl(X,.5*h,0,True); gl(.6*w,.62*h,6,True)
    for n,y in (('glider_wing_left',.24),('glider_wing_right',.5),('glider_tail',.76)): g.im(n,.84*w,y*h,.17*w,.14*h)
R=((pinhole,pin2),(build,build2),(balance,bal2),(distil,dis2),(glide,gli2))
T=('The dark box','The library','The scales','Muddy water','The glider')
H=lambda t,z:f'<div style="font:700 {z}px Helvetica;color:#fff;margin:14px 0 8px">{t}</div>'
b=''
for t,(p,q) in zip(T,R): b+=H(t+': before on the left, after on the right',24)+f'<div style="display:flex;gap:18px">{panel(p,"new",690,185)}{panel(q,"new",690,185)}</div>'
c=''.join(f'<div>{H(t,40)}<div style="display:flex;gap:18px">{panel(p,"new",788,560)}{panel(q,"new",788,560)}</div></div>' for t,(p,q) in zip(T,R))
open('h1.html','w').write(f'<body style="margin:0;background:#8FA0B4"><div style="zoom:.95;padding:10px 20px">{H("On a phone",32)}{b}</div>')
open('h2.html','w').write(f'<body style="margin:0;background:#8FA0B4"><div style="zoom:.42;padding:20px 40px">{H("On iPad: before on the left, after on the right",52)}<div style="display:grid;grid-template-columns:1fr 1fr;gap:20px 60px">{c}</div></div>')
