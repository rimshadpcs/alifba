import math, random
def f(v): return f'{v:.1f}'.rstrip('0').rstrip('.')
def el(x,y,rx,ry,c,rot=0,o=1): return f'<ellipse cx="{f(x)}" cy="{f(y)}" rx="{f(rx)}" ry="{f(ry)}" fill="{c}"'+(f' transform="rotate({f(rot)} {f(x)} {f(y)})"' if rot else '')+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def ci(x,y,r,c,o=1): return el(x,y,r,r,c,0,o)
def rr(x,y,w,h,r,c,o=1): return f'<rect x="{f(x)}" y="{f(y)}" width="{f(w)}" height="{f(h)}" rx="{f(r)}" fill="{c}"'+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def pa(d,c,o=1): return f'<path d="{d}" fill="{c}"'+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def ln(d,c,w,o=1): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{f(w)}" stroke-linecap="round" stroke-linejoin="round"'+(f' stroke-opacity="{o}"' if o<1 else '')+'/>'
def g(s,x=0,y=0,k=1,rot=0,flip=False): return f'<g transform="translate({f(x)} {f(y)}) rotate({f(rot)}) scale({-k if flip else k} {k})">{s}</g>'
_n=[0]
def clip(d,s):
    _n[0]+=1; i=f'c{_n[0]}'
    return f'<clipPath id="{i}"><path d="{d}"/></clipPath><g clip-path="url(#{i})">{s}</g>'
def arch(x,y,w,h,r=None):   # arched top, foot at y+h
    r=w/2 if r is None else r
    return f'M{f(x)} {f(y+h)} V{f(y+r)} A{f(w/2)} {f(r)} 0 0 1 {f(x+w)} {f(y+r)} V{f(y+h)} Z'
def rect(x,y,w,h): return f'M{f(x)} {f(y)} h{f(w)} v{f(h)} h{f(-w)} Z'
SH='#5A3418'
# ---- things, each with its foot at 0,0 ----
def jar(w,h,c,dark,lid,label=True):
    s=rr(-w/2,-h,w,h,w*.2,c)+clip(f'M{f(-w/2)} {f(-h)} h{f(w)} v{f(h)} h{f(-w)}Z',rr(-w/2,-h,w*.24,h,w*.2,dark))
    s+=rr(-w*.44,-h-w*.24,w*.88,w*.3,w*.08,lid)
    if label: s+=rr(-w*.27,-h*.66,w*.6,h*.38,w*.08,'#FFF7E6')+ci(w*.03,-h*.47,w*.1,c)
    return s+rr(w*.3,-h*.86,w*.08,h*.62,w*.04,'#FFFFFF',.45)
def bowls(n=3,w=120):
    cols=[('#7FA6EE','#5B86DB'),('#FFF7E6','#EBDCC0'),('#D98A5E','#BF6F45'),('#8CC0A8','#6BA58C')]; s=''
    for i in range(n):
        c,d=cols[i%4]; y=-i*w*.17
        s+=pa(f'M{f(-w/2)} {f(y-w*.3)} Q{f(-w*.44)} {f(y)} {f(-w*.16)} {f(y)} H{f(w*.16)} Q{f(w*.44)} {f(y)} {f(w/2)} {f(y-w*.3)} Z',c)
        s+=pa(f'M{f(-w/2)} {f(y-w*.3)} Q{f(-w*.44)} {f(y)} {f(-w*.16)} {f(y)} H{f(-w*.02)} Q{f(-w*.26)} {f(y-w*.08)} {f(-w*.3)} {f(y-w*.3)} Z',d)
        s+=rr(-w*.53,y-w*.34,w*1.06,w*.07,w*.035,c)
    return s
def leafp(L,W,c,rot,x=0,y=0): return f'<path d="M0 0 Q{f(-W)} {f(-L*.5)} 0 {f(-L)} Q{f(W)} {f(-L*.5)} 0 0 Z" fill="{c}" transform="translate({f(x)} {f(y)}) rotate({f(rot)})"/>'
def pot(w,h,c='#D07C4F',d='#B4633A',rim='#DE9166'):
    return pa(f'M{f(-w*.44)} {f(-h)} H{f(w*.44)} L{f(w*.32)} 0 H{f(-w*.32)} Z',c)+pa(f'M{f(-w*.44)} {f(-h)} H{f(-w*.18)} L{f(-w*.12)} 0 H{f(-w*.32)} Z',d)+rr(-w/2,-h-w*.12,w,w*.2,w*.05,rim)
def herb(w=80,h=64,flowers=None,k=1.0):
    s=''; G=['#5FA55A','#7ABF6B','#4C8F4E']
    for i,a in enumerate((-62,-40,40,62,-20,20,0)): s+=leafp(w*(1.0+.12*(i%3))*k,w*.24,G[i%3],a,a*w*.003,-h-w*.02)
    if flowers:
        for a,r in ((-46,.86),(-16,1.05),(14,.92),(44,1.0)):
            x=math.sin(math.radians(a))*w*r*k; y=-h-math.cos(math.radians(a))*w*r*k
            for q in range(5): s+=ci(x+math.cos(q*1.2566-1.57)*w*.11,y+math.sin(q*1.2566-1.57)*w*.11,w*.095,flowers)
            s+=ci(x,y,w*.075,'#FFE08A')
    return s+pot(w,h)
def pan(r,c,d,inner): # hangs: hook at 0,0, handle down, round pan
    s=ln('M0 0 V26','#8A5A34',7)+rr(-9,18,18,r*1.1,9,'#7A4A28')+ci(0,18+r*1.1+r*.86,r,d)+ci(r*.07,18+r*1.1+r*.82,r*.92,c)+ci(r*.05,18+r*1.1+r*.86,r*.66,inner)
    return s+ln(f'M{f(r*.3)} {f(18+r*1.1+r*.3)} A{f(r*.72)} {f(r*.72)} 0 0 1 {f(r*.72)} {f(18+r*1.1+r*.7)}','#FFFFFF',r*.08,.45)
def ladle(L,c='#B98545'): return ln(f'M0 0 V{L}',c,11)+pa(f'M-26 {L-4} H26 Q24 {L+34} 0 {L+34} Q-24 {L+34} -26 {L-4} Z',c)+pa(f'M-26 {L-4} H-6 Q-8 {L+30} 0 {L+34} Q-24 {L+34} -26 {L-4} Z','#9A6A33')
def spat(L,c='#C99A5A'): return ln(f'M0 0 V{L}',c,11)+rr(-20,L-6,40,62,12,c)+''.join(rr(-11+k*9,L+8,4.5,34,2,'#9A6A33') for k in range(3))
def crock():
    s=''
    for x,rot,t in ((-20,-14,0),(6,2,1),(26,15,2)):
        tool=(el(0,-196,24,34,'#C99A5A')+el(-3,-194,15,23,'#A8783E') if t==0 else rr(-19,-226,38,66,12,'#D9AE72')+rr(-19,-226,14,66,7,'#B98545') if t==1 else ''.join(ln(f'M0 -150 Q{k} -188 0 -214','#9AA6B8',5) for k in (-34,-14,14,34)))
        s+=f'<g transform="translate({x} -70) rotate({rot}) translate(0 70)">'+rr(-6,-170,12,110,6,'#B98545' if t!=2 else '#8895A8')+tool+'</g>'
    return s+pa('M-52 -96 H52 L44 -8 Q43 0 34 0 H-34 Q-43 0 -44 -8 Z','#7FA6EE')+pa('M-52 -96 H-22 L-20 0 H-34 Q-43 0 -44 -8 Z','#5B86DB')+rr(-58,-108,116,20,10,'#A7C3F5')+rr(-40,-56,82,12,6,'#FFF7E6')
def shelf(w): return rr(-w/2,0,w,22,8,'#B07A4A')+rr(-w/2,14,w,10,5,'#8E5C33')+''.join(pa(f'M{x-13} 22 H{x+13} L{x+(13 if x<0 else -13)*0+0} 72 Z','#8E5C33') for x in (-w/2+50,w/2-50))
def palm(h,k=1,trunk='#A97B4C',dk='#8C6238',G=('#4F9A57','#6BB566','#3F8449')):
    s=pa(f'M{-15*k} 0 Q{-20*k} {-h*.5} {-2*k} {-h} L{12*k} {-h} Q{-2*k} {-h*.5} {17*k} 0 Z',trunk)
    for i in range(1,int(h/(26*k))): 
        t=i*26*k/h; x=(-14-3*math.sin(t*3.1)*2+14*t*.9)*k; s+=ln(f'M{f(x)} {f(-h*t)} q{f(12*k)} {f(9*k)} {f(25*k)} {f(-1*k)}',dk,4*k)
    for i,(a,L) in enumerate(((-98,92),(-62,104),(-26,96),(98,92),(62,104),(26,96),(-122,72),(122,72))):
        r=math.radians(a); x,y=5*k,-h; ex,ey=x+math.sin(r)*L*k,y-math.cos(r)*L*k*.72+L*.22*k; mx,my=x+math.sin(r)*L*.55*k,y-abs(math.cos(r))*L*.5*k-34*k
        s+=pa(f'M{f(x)} {f(y)} Q{f(mx)} {f(my-13*k)} {f(ex)} {f(ey)} Q{f(mx)} {f(my+24*k)} {f(x)} {f(y)} Z',G[i%3])
    for dx,dy in ((-12,10),(4,16),(18,9)): s+=el(5*k+dx*k,-h+dy*k,7*k,10*k,'#B4582E')
    return s
def star8(x,y,r,c,o=1):
    p=[]
    for i in range(16):
        q=r if i%2==0 else r*.66; a=i*math.pi/8-math.pi/2; p.append(f'{f(x+q*math.cos(a))} {f(y+q*math.sin(a))}')
    return pa('M'+' L'.join(p)+' Z',c,o)
def tiles(x0,y0,cols,rows,s,a,b,star,grout):
    o=rr(x0,y0,cols*s,rows*s,0,grout)
    for j in range(rows):
        for i in range(cols):
            x,y=x0+i*s,y0+j*s; o+=rr(x+3,y+3,s-6,s-6,8,a if (i+j)%2==0 else b)
            if (i+j)%2==0: o+=star8(x+s/2,y+s/2,s*.27,star)+ci(x+s/2,y+s/2,s*.09,a)
            else: o+=''.join(pa(f'M{f(x+s/2)} {f(y+s/2)} Q{f(x+s/2+dx*.18*s+dy*.1*s)} {f(y+s/2+dy*.18*s+dx*.1*s)} {f(x+s/2+dx*.3*s)} {f(y+s/2+dy*.3*s)} Q{f(x+s/2+dx*.18*s-dy*.1*s)} {f(y+s/2+dy*.18*s-dx*.1*s)} {f(x+s/2)} {f(y+s/2)} Z',star,.75) for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
    return o
def cloud(x,y,k,c='#FFFFFF',o=.9): return g(pa('M-90 20 Q-96 -10 -58 -12 Q-46 -48 -8 -40 Q22 -62 48 -30 Q92 -34 92 6 Q92 20 78 20 Z',c,o),x,y,k)
def wood(y0,y1,base,dk,lt,seed=3,n=4,W=1920):
    R=random.Random(seed); s=rr(0,y0,W,y1-y0,0,base); H=(y1-y0)/n
    for i in range(n):
        y=y0+i*H
        if i%2: s+=rr(0,y,W,H,0,lt,.35)
        if i: s+=rr(0,y-2,W,4,0,dk,.55)
        x=R.uniform(200,1700); s+=rr(x,y,4,H,0,dk,.55)
        for _ in range(4):
            gx=R.uniform(40,1560); gy=y+R.uniform(.2,.8)*H; L=R.uniform(120,320); s+=ln(f'M{f(gx)} {f(gy)} q{f(L*.25)} {f(R.uniform(-9,9))} {f(L*.5)} 0 t{f(L*.5)} 0',dk,3.5,.32)
    return s
def view(x,y,w,h,horizon=.72): # outside a window: sky, dunes, palms, small houses
    hy=y+h*horizon
    return rr(x,y,w,h,0,'#CDE8F6')+cloud(x+w*.3,y+h*.3,w/420,o=.95)+cloud(x+w*.8,y+h*.18,w/600,o=.8)+pa(f'M{x} {f(hy)} Q{f(x+w*.25)} {f(hy-h*.14)} {f(x+w*.55)} {f(hy)} T{x+w} {f(hy-h*.05)} V{y+h} H{x} Z','#EAD3A0')+pa(f'M{x} {f(hy+h*.1)} Q{f(x+w*.4)} {f(hy-h*.02)} {x+w} {f(hy+h*.12)} V{y+h} H{x} Z','#A8CF86')
def win(x,y,w,h,inner,frame='#FBF1DC',dk='#E3CFA6',sill='#C99A66',bars=True):
    s=pa(arch(x-22,y-22,w+44,h+22),dk)+pa(arch(x-16,y-22,w+38,h+22),frame)+clip(arch(x,y,w,h),inner+pa(f'M{x+w*.62} {y} h{w*.16} l{-w*.42} {h} h{-w*.16} Z','#FFFFFF',.22))
    if bars: s+=rr(x+w/2-6,y,12,h,0,frame)+rr(x,y+h*.52,w,12,0,frame)
    return s+rr(x-48,y+h-4,w+96,28,10,sill)+rr(x-48,y+h+14,w+96,12,6,'#A87846')
def write(name,s,W=1920,H=1080,d='new/svg'): open(f'{d}/{name}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{s}</svg>')
