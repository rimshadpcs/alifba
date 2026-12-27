# phone mock-ups, 844 x 390 points: now (drawn by the app's own code) and new, with the game's things on top
import os
P=os.getcwd(); T='/Users/rimshad/AndroidStudioProjects/Alifba/app/src/main/res/drawable-nodpi/'
W,H=844,390; IH=W*9/16; T0=(H-IH)/2; fx=lambda a:W*a; fy=lambda a:T0+IH*a; k=W/1920
TOY=P+'/../trail/new/svg/stage_%s_1.svg'
def im(p,cx,cy,s): return f'<image href="file://{p}" x="{cx-s/2:.1f}" y="{cy-s/2:.1f}" width="{s}" height="{s}"/>'
def tr(n):
    if os.path.exists(f'{P}/way/old_{n}.png'): return f'{P}/way/old_{n}.png'
    p=T+('trail_'+n if not os.path.exists(T+n+'.png') else n)+'.png'; assert os.path.exists(p),n; return p
def lab(x,y,t): w=len(t)*7+18; return f'<rect x="{x-w/2:.1f}" y="{y-9:.1f}" width="{w}" height="19" rx="9.5" fill="#FFF" fill-opacity=".92"/><text x="{x:.1f}" y="{y+5:.1f}" font-size="12.5" font-weight="700" text-anchor="middle" fill="#5B4636">{t}</text>'
def found(n,x,y,t): return im(tr(n),fx(x),fy(y),67)+lab(fx(x),fy(y)+40,t)
def lan(x,y): return f'<circle cx="{fx(x)}" cy="{fy(y)}" r="27" fill="#FFD98A" fill-opacity=".45"/>'+im(tr('lantern'),fx(x),fy(y),52)
def toy(n,items=(),x=.7): return im(TOY%n,fx(x),fy(.42),146)+''.join(im(tr(i),fx(a),fy(b),50) for i,a,b in items)
def L(n): return ((n,.2,.36),(n,.32,.46),(n,.42,.34))
STOP=[('adam','garden','Adam','What did Allah make? Tap the lanterns!',found('sun',.72,.27,'Sun')+found('round_tree',.26,.56,'Trees')+lan(.5,.56)+lan(.5,.27)+lan(.76,.56)),
('idris','heights','Idris','Allah raised Idris to a high place.',''),
('nuh','shore','Nuh','Help build the ark!',im(tr('ark_frame'),fx(.7),fy(.42),146)+''.join(im(tr('wood_plank'),fx(a),fy(b),50) for _,a,b in L(0))),
('hud','dunes','Hud','Their city, Iram, had tall pillars.',found('tall_pillars',.3,.56,'Tall pillars')+lan(.54,.56)+lan(.78,.56)),
('salih','rocks','Salih','Thamud carved beautiful homes out of solid rock.',found('rock_homes',.3,.56,'Rock homes')+found('she_camel',.56,.56,'The she-camel')+lan(.8,.56)),
('ibrahim','city','Ibrahim','He saw a bright star. But then it set.',found('sky_star',.28,.27,'Star')+lan(.5,.27)+lan(.72,.27)),
('lut','dusk','Lut','Lut left the town at night, as Allah told him.',''),
('ismail','makkah','Ismail','Help build the Kaaba!',toy('kaaba_build',L('kaaba_stone'))),
('ishaq','pasture','Ishaq',"Guests came to Ibrahim's tent.",''),
('yaqub','homestead',"Ya'qub","Ya'qub passed the faith on to his sons.",''),
('yusuf','nile','Yusuf','Store the grain during the good years!',toy('storehouse_fill',L('grain_sack'))),
('ayyub','spring','Ayyub','Cool, fresh water burst out!',found('spring',.5,.55,'The spring')),
('shuayb','madyan',"Shu'ayb",'Balance the scales. Be fair!',toy('scales',L('scale_weight'))),
('musa','egypt','Musa','Musa grew up in the palace of Egypt.',''),
('harun','tur','Harun','Harun helped his brother Musa.',''),
('kifl','steppe','Dhul-Kifl','He was one of the patient.',''),
('dawud','highland','Dawud','The mountains praised Allah with him.',found('rock_hill',.3,.35,'Mountains')+lan(.7,.25)),
('sulayman','antvalley','Sulayman','Help the ants get home!',toy('anthill',L('ant'))),
('ilyas','ridge','Ilyas','Ilyas told his people to worship Allah alone.',''),
('yasa','starfield',"Al-Yasa'",'Put his star among the prophets.',toy('star_rise',(('star_piece',.25,.4),))),
('yunus','coast','Yunus','The whale brought Yunus safely to the shore.',found('whale',.5,.55,'The whale')),
('zakariyya','courtyard','Zakariyya','There was always food there!',found('dish_bread',.5,.5,'Food')),
('yahya','olive','Yahya','Yahya was kind to his parents.',''),
('isa','palmgrove',"'Isa","By Allah's power, the baby spoke.",found('cradle',.5,.55,'The cradle')),
('muhammad','calm','Muhammad ﷺ','Allah sent the Quran to him.',found('quran_stand',.5,.5,'The Quran'))]
def bg(n,new): 
    r=lambda f,x=0,w=1920:f'<image href="file://{P}/{f}" x="{x*k:.2f}" y="{T0:.2f}" width="{w*k:.2f}" height="{IH:.2f}"/>'
    return r(f'svg/{n}_sky.svg',-600,2520)+r(f'svg/{n}_far.svg',-600,2520)+r(f'svg/{n}_front.svg',-600,2520)+r(f'way/{n}.png') if new else r(f'now/{n}.png')
def phone(n,t,text,body,new): return f'<svg class=f viewBox="0 0 {W} {H}" xmlns="http://www.w3.org/2000/svg" font-family="Avenir Next">{bg(n,new)}{body}<circle cx="82" cy="40" r="21" fill="#FFF"/><path d="M88 31 L78 40 L88 49" fill="none" stroke="#5B4636" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><text x="{W/2}" y="47" font-size="20" font-weight="800" text-anchor="middle" fill="#FFF" stroke="#5B4636" stroke-width="4" paint-order="stroke">{t}</text><rect x="110" y="312" width="624" height="58" rx="20" fill="#FFFBF0"/><text x="{W/2}" y="347" font-size="16" font-weight="600" text-anchor="middle" fill="#3B2F2A">{text}</text></svg>'
CSS='<meta charset=utf8><style>body{margin:0;background:#FFF8EA;font-family:"Avenir Next",sans-serif;color:#3B2F2A;padding:26px 30px;width:1500px;box-sizing:border-box}h1{font-size:30px;margin:0 0 4px}p{font-size:18px;margin:0 0 14px;color:#6B5A4E}.g{display:grid;grid-template-columns:712px 712px;gap:14px 16px}svg.f{width:712px;box-sizing:border-box;border:7px solid #2B2B2B;border-radius:30px;display:block}</style>'
J=[]
for c,(num,a,b,t) in enumerate(((72,0,5,'Chapter 1: the first prophets'),(73,5,11,"Chapter 2: Ibrahim's family"),(74,11,18,'Chapter 3: patience and power'),(75,18,25,'Chapter 4: the last prophets'))):
    open(f'a{num}.html','w').write(CSS+f"<h1>Prophets' trail backgrounds, {t}</h1><p>Left: now, drawn by the app's own code. Right: new. Mock-ups at phone size, with some of the game's things on top.</p><div class=g>"+''.join(phone(n,ti,tx,bo,q) for _,n,ti,tx,bo in STOP[a:b] for q in (0,1))+'</div>'); J.append(f'a{num}.html,{num}.png,1500,{int(112+(b-a)*(712*390/844+14+8)+16)}')
G=.72; CH=.5
def frame(a,b,q,i): # the walk from one land to the next, as the apps would layer it
    s=(0,.36,.72)[i]; t=s/G; r=lambda f,x,o='':f'<image href="file://{P}/svg/{f}.svg" x="{(x*1920-600)*k:.2f}" y="{T0:.2f}" width="{2520*k:.2f}" height="{IH:.2f}" {o}/>'
    e=(CH-s)*W; bl=.09*W
    m=''
    for z,c,x1,x2 in (('m','#000',e-bl,e+bl),('n','#fff',e+bl*.5,e+bl)): m+=f'<linearGradient id="{z}{q}{i}" gradientUnits="userSpaceOnUse" x1="{x1:.1f}" x2="{x2:.1f}" y1="0" y2="0"><stop offset="0" stop-color="{c}"/><stop offset="1" stop-color="{"#fff" if z=="m" else "#000"}"/></linearGradient><mask id="k{z}{q}{i}" maskUnits="userSpaceOnUse" x="0" y="0" width="{W}" height="{H}"><rect width="{W}" height="{H}" fill="url(#{z}{q}{i})"/></mask>'
    def far(f,x,o=''): # the hills carry on as their own mirror image past either edge
        w=2520*k; x0=(x*1920-600)*k; one=f'<image href="file://{P}/svg/{f}.svg" width="{w:.2f}" height="{IH:.2f}"/>'
        return f'<g {o}>'+f'<g transform="translate({x0:.2f} {T0:.2f})">{one}</g>'+''.join(f'<g transform="translate({u:.2f} {T0:.2f}) scale(-1 1)">{one}</g>' for u in (x0+2*w-.5,x0+.5))+'</g>'
    body=r(a+'_sky',0)+r(b+'_sky',0,f'opacity="{t}"')+far(a+'_far',-s*.5,f'opacity="{1 if t<.5 else 2-2*t}"')+far(b+'_far',(G-s)*.5,f'opacity="{min(1,2*t)}"')+f'<g mask="url(#kn{q}{i})">{r(a+"_front",-s)}</g><g mask="url(#km{q}{i})">{r(b+"_front",G-s)}</g>'
    return f'<svg class=f viewBox="0 0 {W} {H}" xmlns="http://www.w3.org/2000/svg"><defs>{m}</defs>{body}<image href="file://{P}/way/walk_{q}{i}.png" x="0" y="{T0:.2f}" width="{W}" height="{IH:.2f}"/></svg>'
open('a76.html','w').write(CSS.replace('712px 712px','470px 470px 470px').replace('svg.f{width:712px','svg.f{width:470px').replace('gap:14px 16px','gap:14px 14px')+"<h1>Walking from one land into the next</h1><p>Left: the child on the way. Middle: the land slides as they arrive. Right: the new stop. The same walk as now.</p><div class=g>"+''.join(frame(a,b,q,i) for a,b,q in (('dunes','rocks','a'),('highland','antvalley','b'),('city','dusk','c')) for i in range(3))+'</div>'); J.append('a76.html,76.png,1500,838')
open('view/jobs2','w').write('\n'.join(J))
