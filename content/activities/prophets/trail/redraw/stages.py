# the eight moving pieces, put together from their parts, at the start, half way and at the end (the app would move the parts)
from base import *
import animals as a, objects as o, places as p
A,O,L=a.C,o.C,p.C
def trough(level): # 0 empty to 1 full
    s=open('lib/quran-zoo/zoo_trough.svg').read(); s=s[s.index('>')+1:s.rindex('</svg>')]
    i=s.index('<ellipse cx="256" cy="244" rx="186"'); j=s.index('<rect x="150" y="262"')
    IN='M70 244 a186 27 0 1 0 372 0 a186 27 0 1 0 -372 0 Z'
    w='' if level<=0 else s[i:j] if level>=1 else clip(IN,el(256,268-10*level,186,27,'#5E9FDB')+el(262,274-10*level,160,18,'#8FCBF0'))
    return s[:i]+el(256,244,186,27,'#5E3D22')+w+s[j:]
o.X['trough_empty']=trough(0); o.X['trough_full']=trough(1); o.X.pop('trough',None)
o.X['cup_empty']=o.cup(0)
at=lambda s,cx,cy,k:g(s,512*cx-256*k,512*cy-256*k,k)
def drink(l): return at(A['she_camel'],.39,.5,.8)+at(trough(l),.77,.76,.48)
def cupf(l): 
    jet='' if l in(0,1) else ln('M176 190 Q300 120 372 300','#57AEE6',20)+ln('M180 186 Q300 124 370 290','#D3EEFC',6)
    return at(O['spring'],.31,.42,.74)+at(o.cup(1 if l==1 else 0),.76,.72,.5)+jet+(''.join(ci(x,y,6,'#57AEE6') for x,y in ((350,300),(396,296),(372,276))) if jet else '')
def hill(t): return L['ant_nest']+('' if t is None else at(A['ant'],-.3+.8*t,.86-.2*t,.3*(1-.35*t)))
def star(u): return O['eleven_stars']+('' if u==0 else ci(256,512*(1.02-.52*u),150*u,'#FFF1B8',.28*u)+at(O['star_piece'],.5,1.02-.52*u,.24+.2*u))
def chain(n): 
    R=[(.36+.14*(k%3),.5+.15*(k//3)-.075) for k in range(n)]
    if n==0: return O['armour_frame']
    if n==6: return o.X['armour_done']
    return O['armour_frame']+f'<g opacity=".5">{o.X["armour_done"]}</g>'+''.join(at(o.ring(190,64),x,y,.2) for x,y in R)
def storef(l): return o.X['storehouse_open']+(o.grain(l) if l else '')
def fam(): return ''
ST={'scales':(o.X['scales_0'],o.X['scales_1'],o.X['scales_2']),'chain':(chain(0),chain(3),chain(6)),'anthill':(hill(.02),hill(.62),hill(None)),'kaaba_build':(O['kaaba_frame'],o.X['kaaba_wall_4'],o.X['kaaba_done']),
 'camel_drink':(drink(0),drink(.5),drink(1)),'storehouse_fill':(storef(0),storef(.5),storef(1)),'cup_fill':(cupf(0),cupf(.5),cupf(1)),'star_rise':(star(0),star(.5),star(1))}
