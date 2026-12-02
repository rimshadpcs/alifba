import random, math, sys
W,H=1920,1080
out=sys.argv[1]
def el(cx,cy,rx,ry,c,o=1): return f'<ellipse cx="{cx:.0f}" cy="{cy:.0f}" rx="{rx:.0f}" ry="{ry:.0f}" fill="#{c}"'+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def rc(x,y,w,h,c,r=0,o=1): return f'<rect x="{x:.0f}" y="{y:.0f}" width="{w:.0f}" height="{h:.0f}" rx="{r:.0f}" fill="#{c}"'+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def pg(pts,c,o=1): return f'<polygon points="{" ".join(f"{x:.0f},{y:.0f}" for x,y in pts)}" fill="#{c}"'+(f' fill-opacity="{o}"' if o<1 else '')+'/>'
def shadow(x,y,w): return el(x,y,w/2,w*0.09,'000000',0.12)
def tree(x,y,s,c1='4E9E4A',c2='6BB85E',fruit=None):
    r=[shadow(x,y,s*0.9), rc(x-s*0.06,y-s*0.5,s*0.12,s*0.5,'8F5F36',s*0.03), el(x,y-s*0.62,s*0.36,s*0.3,c1), el(x-s*0.2,y-s*0.5,s*0.24,s*0.2,c1), el(x+s*0.2,y-s*0.5,s*0.24,s*0.2,c1), el(x-s*0.08,y-s*0.7,s*0.2,s*0.16,c2)]
    if fruit:
        for dx,dy in ((-.2,-.5),(.12,-.62),(.24,-.46),(-.04,-.78),(-.26,-.66)): r.append(el(x+dx*s,y+dy*s,s*0.035,s*0.035,fruit))
    return ''.join(r)
PALM='<path d="M58 168 C58 145 62 125 66 108 L71 109 C67 126 64 146 65 168 Z" fill="#8F5F36"/><path d="M68 106 C56 92 38 96 34 114 C46 104 56 105 68 106 Z" fill="#2F8A49"/><path d="M68 106 C64 90 50 82 38 86 C50 90 58 98 68 106 Z" fill="#2F8A49"/><path d="M68 106 C60 94 62 80 68 74 C74 80 76 94 68 106 Z" fill="#3FA45B"/><path d="M68 106 C72 90 86 82 98 86 C86 90 78 98 68 106 Z" fill="#3FA45B"/><path d="M68 106 C80 92 98 96 102 114 C90 104 80 105 68 106 Z" fill="#3FA45B"/>'
def palm(x,y,s):
    k=s/95
    return shadow(x,y,s*0.5)+f'<g transform="translate({x-61.5*k:.0f} {y-168*k:.0f}) scale({k:.3f})">{PALM}</g>'
def hill(x,y,w,h,c,cl,snow=False):
    p=[(x-w/2,y),(x-w*0.34,y-h*0.55),(x-w*0.16,y-h*0.7),(x-w*0.02,y-h),(x+w*0.14,y-h*0.78),(x+w*0.3,y-h*0.5),(x+w/2,y)]
    r=shadow(x,y,w)+pg(p,c)+pg([(x-w*0.02,y-h),(x+w*0.14,y-h*0.78),(x+w*0.3,y-h*0.5),(x+w/2,y),(x+w*0.12,y)],cl)
    if snow: r+=pg([(x-w*0.02,y-h),(x+w*0.1,y-h*0.82),(x+w*0.03,y-h*0.76),(x-w*0.04,y-h*0.84),(x-w*0.11,y-h*0.78)],'FFFFFF')
    return r
def house(x,y,w,h,c='D8B98A',cd='BFA070',lit=False):
    win='F6C445' if lit else '6E4526'
    return shadow(x,y,w*1.1)+rc(x-w/2,y-h,w,h,c,6)+rc(x,y-h,w/2,h,cd,6)+rc(x-w/2-6,y-h-10,w+12,16,cd,6)+rc(x-w*0.1,y-h*0.5,w*0.2,h*0.5,win,w*0.1)+rc(x-w*0.38,y-h*0.72,w*0.14,h*0.2,win,4)+rc(x+w*0.24,y-h*0.72,w*0.14,h*0.2,win,4)
def tent(x,y,s,c='E9DCC0',cd='C9B48E',stripe='B5533C'):
    return shadow(x,y,s*1.3)+pg([(x-s*0.65,y),(x,y-s*0.7),(x+s*0.65,y)],c)+pg([(x,y-s*0.7),(x+s*0.65,y),(x+s*0.18,y)],cd)+pg([(x-s*0.14,y),(x,y-s*0.42),(x+s*0.14,y)],'5A3A1E')+rc(x-s*0.03,y-s*0.82,s*0.06,s*0.16,'8F5F36')+pg([(x-s*0.42,y-s*0.25),(x-s*0.36,y-s*0.31),(x-s*0.2,y-s*0.06),(x-s*0.28,y-s*0.06)],stripe)
def pond(x,y,rx,ry,edge='DCCB95'):
    return el(x,y,rx,ry,edge)+el(x,y,rx*0.86,ry*0.8,'7FA6EE')+el(x-rx*0.25,y-ry*0.2,rx*0.3,ry*0.14,'B7CEF6')
def rock(x,y,s,c,cl): return el(x,y,s/2,s*0.32,c)+el(x-s*0.08,y-s*0.1,s*0.25,s*0.14,cl)
def tuft(x,y,c,u=22):
    return ''.join(pg([(x+(k-.35)*u,y),(x+k*u*1.5,y-u*(1.9 if k==0 else 1.4)),(x+(k+.35)*u,y)],c) for k in (-1,0,1))
def flower(x,y,c): return el(x,y,11,11,'FFFFFF')+el(x,y,5,5,c)
def pillar(x,y,w,h,c='D9C7A3',cd='BCA982'):
    return shadow(x,y,w*1.8)+rc(x-w/2,y-h,w,h,c)+rc(x,y-h,w/2,h,cd)+rc(x-w*0.75,y-h-w*0.3,w*1.5,w*0.35,cd,4)+rc(x-w*0.75,y-w*0.3,w*1.5,w*0.3,cd,4)
def tower(x,y,w,h,c='D8B98A',cd='BFA070'):
    r=shadow(x,y,w*1.2)
    for i in range(4):
        ww=w*(1-i*0.2); hh=h/4
        r+=rc(x-ww/2,y-hh*(i+1),ww,hh+2,c,4)+rc(x,y-hh*(i+1),ww/2,hh+2,cd,4)
    return r+rc(x-w*0.07,y-h*0.22,w*0.14,h*0.22,'6E4526',w*0.07)
def rockhome(x,y,w,h,c='B5694C',cl='CF8A6A'):
    r=shadow(x,y,w)+pg([(x-w/2,y),(x-w*0.46,y-h*0.8),(x-w*0.2,y-h),(x+w*0.25,y-h*0.92),(x+w/2,y-h*0.6),(x+w/2,y)],c)+pg([(x+w*0.05,y-h*0.96),(x+w*0.25,y-h*0.92),(x+w/2,y-h*0.6),(x+w/2,y),(x+w*0.2,y)],cl)
    for dx,s in ((-.28,.2),(.0,.26),(.3,.18)):
        r+=rc(x+dx*w-w*s*0.3,y-h*s*1.6,w*s*0.6,h*s*1.6,'5A2E22',w*s*0.3)
    return r
def well(x,y,s):
    return shadow(x,y,s*1.2)+rc(x-s*0.42,y-s*0.42,s*0.84,s*0.42,'9AA3B5',8)+rc(x-s*0.5,y-s*0.5,s,s*0.16,'B9C1D0',8)+rc(x-s*0.4,y-s,s*0.07,s*0.52,'8F5F36')+rc(x+s*0.33,y-s,s*0.07,s*0.52,'8F5F36')+rc(x-s*0.5,y-s*1.08,s,s*0.12,'B07A4A',6)
def sheep(x,y,s):
    return shadow(x,y,s)+rc(x-s*0.26,y-s*0.3,s*0.07,s*0.3,'4A3B32')+rc(x+s*0.16,y-s*0.3,s*0.07,s*0.3,'4A3B32')+el(x,y-s*0.42,s*0.4,s*0.26,'FFFFFF')+el(x-s*0.2,y-s*0.56,s*0.16,s*0.13,'FFFFFF')+el(x+s*0.16,y-s*0.58,s*0.18,s*0.13,'F3F0EA')+el(x+s*0.42,y-s*0.5,s*0.13,s*0.11,'4A3B32')
def plank(x,y,w,a=0): return f'<g transform="rotate({a} {x:.0f} {y:.0f})">'+rc(x-w/2,y-w*0.08,w,w*0.16,'B07A4A',6)+rc(x-w/2,y-w*0.08,w,w*0.05,'C28A55',6)+'</g>'
def bush(x,y,s,c1,c2): return el(x,y,s*0.5,s*0.3,c1)+el(x-s*0.25,y-s*0.12,s*0.3,s*0.24,c1)+el(x+s*0.2,y-s*0.16,s*0.32,s*0.26,c2)
def sack(x,y,s): return shadow(x,y,s)+el(x,y-s*0.36,s*0.36,s*0.38,'D9B77E')+rc(x-s*0.12,y-s*0.84,s*0.24,s*0.16,'C9A56A',6)+rc(x-s*0.16,y-s*0.72,s*0.32,s*0.06,'8F5F36',3)

def scatter(rnd,n,fn,ymin=20,ymax=1060,avoid=((330,560),)):
    r=[]
    while len(r)<n:
        x=rnd.uniform(30,W-30); y=rnd.uniform(ymin,ymax)
        if any(a<y<b for a,b in avoid): continue
        r.append((y,fn(x,y)))
    return [s for _,s in sorted(r)]

def base(seed,g,p,blade,rk,rkl,fl=None,extra_patch=None):
    rnd=random.Random(seed)
    o=[rc(0,0,W,H,g)]
    for cx,cy,w in ((300,760,900),(1420,900,1050),(960,60,1200),(1700,240,700),(180,220,620)):
        o.append(el(cx,cy,w/2,120,p))
    o+=scatter(rnd,14,lambda x,y:rock(x,y,rnd.uniform(40,70),rk,rkl),ymin=640,avoid=())
    o+=scatter(rnd,22,lambda x,y:tuft(x,y,blade),ymin=640,avoid=())
    if fl: o+=scatter(rnd,16,lambda x,y:flower(x,y,fl),ymin=640,avoid=())
    return o,rnd
def night(o,a): o.append(rc(0,0,W,H,'1F2A52',0,a))

SC={}
# ---- Chapter 1
def adam():
    o,r=base(1,'8FD07A','7BC267','3F934A','A7ADB5','C6CBD2','F28FB1')
    o.append(pond(690,250,150,56,'BFE0A0'))
    for x,y,s,f in ((170,300,230,'E8573F'),(400,280,170,None),(960,310,290,'E8573F'),(1240,270,180,'F6C445'),(1500,300,230,None),(1760,285,190,'E8573F')): o.append(tree(x,y,s,fruit=f))
    for x,y in ((560,150),(820,120),(1100,160),(1380,140),(300,130),(1650,130)): o.append(flower(x,y,'F28FB1'))
    o+= [bush(140,1060,420,'4E9E4A','6BB85E'),bush(1790,1070,460,'4E9E4A','6BB85E'),tree(60,1020,330,fruit='F6C445'),tree(1870,1000,300,fruit='E8573F')]
    return o
def idris():
    o,r=base(2,'BFC7D3','AEB8C8','6F8A6B','6F7787','8C94A3')
    for x,w,h in ((250,520,230),(1620,560,250),(620,380,170),(1280,400,180)): o.append(hill(x,300,w,h,'8791A3','A3ACBC',True))
    o.append(hill(960,310,640,290,'7A8496','98A2B4',True))
    o+= [rock(120,1010,260,'6F7787','8C94A3'),rock(1800,1030,300,'6F7787','8C94A3'),rock(330,1060,160,'7A8496','98A2B4')]
    night(o,0.16)
    for x,y,s in ((960,36,26),(420,70,12),(1500,60,14),(1180,40,10),(700,50,10)):
        o.append(pg([(x+s*math.cos(math.radians(a))*(1 if i%2==0 else .42),y+s*math.sin(math.radians(a))*(1 if i%2==0 else .42)) for i,a in enumerate(range(-90,270,36))],'F6C445' if s>20 else 'FFF6DC'))
    return o
def nuh():
    o,r=base(3,'9ED3C0','8FC9B4','3F8F7A','8A6A4A','A8845E')
    o.append(rc(0,0,W,110,'6C9BEA')); o.append('<path d="M0 110 C160 80 320 140 480 110 C640 80 800 140 960 110 C1120 80 1280 140 1440 110 C1600 80 1760 140 1920 110 V60 H0 Z" fill="#6C9BEA"/>')
    o.append('<path d="M0 150 C160 120 320 180 480 150 C640 120 800 180 960 150 C1120 120 1280 180 1440 150 C1600 120 1760 180 1920 150 V110 H0 Z" fill="#B7CEF6" fill-opacity="0.6"/>')
    for x,y,rx in ((330,250,130),(1560,260,150),(980,740,120),(250,880,170),(1650,860,190)): o.append(pond(x,y,rx,rx*0.36,'B9DCCB'))
    for x,y,w,a in ((700,270,170,-8),(760,300,150,6),(1150,280,180,4),(1210,250,140,-12),(520,960,200,10),(1380,1000,190,-6)): o.append(plank(x,y,w,a))
    o.append(hill(1820,300,420,210,'8E9BB5','A3AEC4',True))
    return o
def hud():
    o,r=base(4,'F2C98A','F8DCAB','B58A45','D09A55','E0B273')
    for y,x0 in ((640,100),(760,900),(900,300),(1010,1200),(180,500),(130,1300)):
        o.append(f'<path d="M{x0} {y} C{x0+140} {y-46} {x0+300} {y-46} {x0+460} {y} C{x0+300} {y-18} {x0+140} {y-18} {x0} {y} Z" fill="#E0AE6A"/>')
    for x,h in ((200,230),(290,270),(380,210),(1500,250),(1600,280),(1700,220)): o.append(pillar(x,300,46,h))
    o.append(tower(960,305,300,250))
    o+=[pillar(110,1060,70,300),pillar(1830,1070,70,260)]
    return o
def salih():
    o,r=base(5,'DCA583','CB8E6B','8E8A4E','A8644A','C27E62')
    for x,w,h in ((300,560,250),(960,460,210),(1600,600,260)): o.append(rockhome(x,300,w,h))
    o.append(pond(1260,720,130,46,'E8C3A6'))
    o+=[rock(140,1030,300,'A8644A','C27E62'),rock(1790,1040,340,'A8644A','C27E62'),tuft(700,700,'8E8A4E',30),tuft(360,700,'8E8A4E',30)]
    return o
# ---- Chapter 2
def ibrahim():
    o,r=base(6,'E2CFA6','D2BC8E','8FA65A','B08A62','C9A57C')
    o.append(tower(300,305,300,260))
    for x,w,h in ((620,170,130),(800,130,100),(1180,180,140),(1370,140,105),(1720,190,135)): o.append(house(x,295+ (5 if w>150 else 0),w,h))
    o+=[palm(990,300,230),palm(1540,295,190),palm(90,1060,360),palm(1840,1050,330)]
    return o
def lut():
    o,r=base(7,'C4B3BE','B3A1AE','7F8F6A','8B7F8C','A699A8')
    for x,w,h in ((1300,460,210),(1660,520,240)): o.append(hill(x,300,w,h,'8B7F8C','A699A8'))
    night(o,0.42)
    for x,w,h in ((180,170,130),(380,140,105),(570,180,140),(760,130,100),(940,160,120)): o.append(house(x,298,w,h,'9C8E9E','83768A',True))
    for x,y,s in ((300,60,12),(700,40,10),(1100,70,12),(1500,40,10),(1780,80,12)): o.append(el(x,y,s/2,s/2,'FFF6DC'))
    return o
def ismail():
    o,r=base(8,'EBD5A2','DEC38B','8FA65A','9A958C','B8B3AA')
    for x,w,h in ((240,560,250),(700,400,180),(1260,420,190),(1680,600,260)): o.append(hill(x,300,w,h,'A39E94','BDB8AE'))
    o.append(well(980,300,120))
    o+=[rock(130,1030,280,'9A958C','B8B3AA'),rock(1800,1040,320,'9A958C','B8B3AA')]
    return o
def ishaq():
    o,r=base(9,'B5D889','A3CC78','5C9F4B','A7ADB5','C6CBD2','F6C445')
    o.append(tent(360,300,300))
    for x,y,s in ((820,270,110),(960,300,130),(1090,265,100),(1230,295,120)): o.append(sheep(x,y,s))
    o+=[tree(1560,305,260),tree(1780,285,190),tree(80,1040,340),bush(1800,1070,440,'5C9F4B','7DBB62')]
    return o
def yaqub():
    o,r=base(10,'CBD59C','B8C587','6E8F45','A39A7C','BDB596')
    for y in (150,200,250):
        for x in range(1180,1900,70): o.append(tuft(x,y,'6E8F45',16))
    o+=[tree(200,300,240,'6E8F45','8AA85B'),well(620,300,130),tent(1000,300,280),tree(430,275,170,'6E8F45','8AA85B'),tree(70,1040,330,'6E8F45','8AA85B'),tree(1860,1030,300,'6E8F45','8AA85B')]
    return o
def yusuf():
    o,r=base(11,'EBD58C','DDBF62','C49A2E','B9925A','D2AE78')
    o.append('<path d="M0 40 C320 10 640 90 960 50 C1280 10 1600 90 1920 40 V130 C1600 180 1280 100 960 140 C640 180 320 100 0 130 Z" fill="#6C9BEA"/>')
    o.append('<path d="M0 78 C320 48 640 128 960 88 C1280 48 1600 128 1920 78 V90 C1600 140 1280 60 960 100 C640 140 320 60 0 90 Z" fill="#B7CEF6" fill-opacity="0.7"/>')
    for row,y in enumerate((200,250,300)):
        for x in range(520+row*20,1420,56): o.append(tuft(x,y,'C49A2E',18))
    o+=[palm(180,300,250),palm(360,285,190),palm(1560,300,240),palm(1760,285,200),sack(1230,730,90),sack(1310,750,80),palm(80,1060,360),palm(1850,1050,330)]
    return o

# ---- Chapter 3
def birds(x,y,s,c='4A4F5A'):
    return ''.join(f'<path d="M{x+dx-s:.0f} {y+dy:.0f} Q{x+dx-s/2:.0f} {y+dy-s*0.7:.0f} {x+dx:.0f} {y+dy:.0f} Q{x+dx+s/2:.0f} {y+dy-s*0.7:.0f} {x+dx+s:.0f} {y+dy:.0f}" stroke="#{c}" stroke-width="{s*0.22:.0f}" fill="none" stroke-linecap="round"/>' for dx,dy in ((0,0),(s*2.6,-s*0.9),(s*4.6,s*0.4),(s*1.4,s*1.3)))
def mound(x,y,s): return shadow(x,y,s*1.2)+pg([(x-s*0.6,y),(x-s*0.2,y-s*0.5),(x,y-s*0.62),(x+s*0.22,y-s*0.5),(x+s*0.6,y)],'B58A45')+pg([(x,y-s*0.62),(x+s*0.22,y-s*0.5),(x+s*0.6,y),(x+s*0.16,y)],'D09A55')+el(x,y-s*0.3,s*0.11,s*0.09,'3A2A22')
def stall(x,y,s,c):
    return shadow(x,y,s*1.2)+rc(x-s*0.5,y-s*0.45,s,s*0.45,'B07A4A',6)+rc(x-s*0.46,y-s*0.9,s*0.06,s*0.5,'8F5F36')+rc(x+s*0.4,y-s*0.9,s*0.06,s*0.5,'8F5F36')+pg([(x-s*0.62,y-s*0.86),(x+s*0.62,y-s*0.86),(x+s*0.5,y-s*1.08),(x-s*0.5,y-s*1.08)],c)+''.join(el(x+dx*s,y-s*0.5,s*0.09,s*0.08,cc) for dx,cc in ((-.28,'E8573F'),(-.06,'F6C445'),(.16,'8FA65A'),(.34,'E8573F')))
def pyramid(x,y,w,h): return shadow(x,y,w)+pg([(x-w/2,y),(x,y-h),(x+w/2,y)],'E3C078')+pg([(x,y-h),(x+w/2,y),(x+w*0.1,y)],'C9A55C')
def reeds(x,y,s): return ''.join(rc(x+dx,y-h,6,h,'5FAE57',3)+el(x+dx+3,y-h,7,16,'7A4526') for dx,h in ((0,s),(18,s*0.8),(36,s*1.1),(54,s*0.7)))
def ayyub():
    o,r=base(21,'C3DDA0','B0D08C','5C9F4B','A7ADB5','C6CBD2','FFFFFF')
    for x,w,h in ((260,420,150),(1640,480,170)): o.append(hill(x,300,w,h,'9DBF86','B2CF9C'))
    o+=[tree(700,300,230),tent(1180,300,240),tree(1420,280,160),rock(960,270,90,'A7ADB5','C6CBD2'),tree(90,1040,330),bush(1800,1070,420,'5C9F4B','7DBB62')]
    return o
def shuayb():
    o,r=base(22,'E8D2B0','DBC09A','A89A5A','B08A62','C9A57C')
    for x,w,h in ((200,180,135),(1740,190,140)): o.append(house(x,298,w,h))
    for x,c in ((520,'B5533C'),(820,'4A7FE0'),(1120,'3FA45B'),(1420,'E8B33A')): o.append(stall(x,300,210,c))
    o+=[palm(360,295,200),palm(1580,295,200),sack(660,300,70),sack(1270,300,70),palm(90,1060,360),palm(1840,1050,330)]
    return o
def musa():
    o,r=base(23,'F0DDA6','E4CC8C','A89A5A','C9A56A','D9B77E')
    for x,w,h in ((420,360,230),(700,280,180),(940,220,140)): o.append(pyramid(x,300,w,h))
    o+=[palm(180,300,240),palm(1300,295,210),palm(1480,300,250),palm(1700,290,200),reeds(1100,300,70),reeds(1560,300,60),palm(80,1060,360),palm(1850,1050,330)]
    return o
def harun():
    o,r=base(24,'C9B8A0','B8A58C','7F8F56','7F7468','9A8E80')
    for x,w,h in ((260,480,200),(1640,520,220)): o.append(hill(x,300,w,h,'8C7F70','A69886'))
    o.append(hill(960,310,760,300,'7A6E62','95887A'))
    o+=[tent(520,300,170),tent(1380,300,170),rock(130,1030,280,'7F7468','9A8E80'),rock(1800,1040,320,'7F7468','9A8E80')]
    return o
def dhul_kifl():
    o,r=base(25,'D6CFA3','C6BE8E','8A8F4E','A39A7C','BDB596','C58BD0')
    for x,w,h in ((300,460,160),(1100,520,180),(1650,420,150)): o.append(hill(x,300,w,h,'B3AC80','C8C198'))
    o+=[tree(640,300,230,'8A8F4E','A3A862'),tree(1400,285,180,'8A8F4E','A3A862'),house(900,296,150,110)]
    for x,y in ((500,150),(780,120),(1250,140),(1560,160)): o.append(flower(x,y,'C58BD0'))
    o+=[tree(70,1040,330,'8A8F4E','A3A862'),bush(1800,1070,440,'8A8F4E','A3A862')]
    return o
def dawud():
    o,r=base(26,'A9D4A0','96C68E','4E9E6A','A7ADB5','C6CBD2','FFFFFF')
    for x,w,h in ((240,520,240),(620,420,200),(1000,360,160)): o.append(hill(x,300,w,h,'7FA890','98BDA6',True))
    o+=[birds(1260,120,22),birds(1560,190,18),tree(1500,300,220,'4E9E6A','6BB886'),tree(1740,285,180,'4E9E6A','6BB886'),tree(80,1040,340,'4E9E6A','6BB886'),bush(1800,1070,440,'4E9E6A','6BB886')]
    return o
def sulayman():
    o,r=base(27,'E3C99A','D4B67F','8FA65A','B08A62','C9A57C')
    for x,w,h in ((200,440,170),(1720,480,190)): o.append(hill(x,300,w,h,'C9A873','DBBE8E'))
    for x,s in ((560,150),(760,110),(1300,130),(1480,100)): o.append(mound(x,300,s))
    o+=[palm(980,300,240),palm(1120,290,190),mound(260,780,120),mound(1620,820,110),palm(90,1060,360),palm(1840,1050,330)]
    return o

# ---- Chapter 4
def stream(y,amp=26,w=46,c='7FA6EE'):
    d=f'M-20 {y} '+' '.join(f'Q{x+120} {y+(amp if i%2==0 else -amp)} {x+240} {y}' for i,x in enumerate(range(-20,1940,240)))
    return f'<path d="{d}" stroke="#DCCB95" stroke-width="{w+18}" fill="none"/><path d="{d}" stroke="#{c}" stroke-width="{w}" fill="none"/><path d="{d}" stroke="#B7CEF6" stroke-width="5" fill="none" transform="translate(0 -8)"/>'
def stars(pts,big=None):
    o=''
    for x,y,sz in pts:
        o+=pg([(x+sz*math.cos(math.radians(a))*(1 if i%2==0 else .42),y+sz*math.sin(math.radians(a))*(1 if i%2==0 else .42)) for i,a in enumerate(range(-90,270,36))],'F6C445' if sz>20 else 'FFF6DC')
    return o
def ship(x,y,s):
    return shadow(x,y,s*1.1)+rc(x-s*0.02,y-s*0.95,s*0.04,s*0.7,'8F5F36')+pg([(x+s*0.04,y-s*0.92),(x+s*0.4,y-s*0.34),(x+s*0.04,y-s*0.34)],'FFFFFF')+pg([(x-s*0.04,y-s*0.8),(x-s*0.3,y-s*0.34),(x-s*0.04,y-s*0.34)],'E6E6EE')+pg([(x-s*0.5,y-s*0.28),(x+s*0.5,y-s*0.28),(x+s*0.36,y),(x-s*0.36,y)],'B07A4A')+rc(x-s*0.5,y-s*0.3,s,s*0.07,'C28A55',4)
def arch(x,y,w,h):
    return shadow(x,y,w*1.2)+el(x,y-h*0.62,w/2,h*0.38,'D8B98A')+rc(x-w/2,y-h*0.62,w,h*0.62,'D8B98A')+rc(x,y-h*0.62,w/2,h*0.62,'C9AA7A')+el(x,y-h*0.5,w*0.28,h*0.3,'5E7FB5')+rc(x-w*0.28,y-h*0.5,w*0.56,h*0.5,'5E7FB5')+el(x,y-h*0.42,w*0.07,h*0.09,'F6C445')+rc(x-w*0.62,y-10,w*1.24,14,'BFA070',4)
def ilyas():
    o,r=base(31,'D9C8A8','C9B692','8FA65A','A39480','BDAE98')
    for x,w,h in ((260,520,220),(1000,420,170),(1660,560,240)): o.append(hill(x,300,w,h,'B8A486','CDBB9E'))
    o+=[tree(560,300,210,'7F9A52','98B268'),house(760,296,160,120),house(930,298,120,92),tree(1280,290,180,'7F9A52','98B268'),tree(80,1040,330,'7F9A52','98B268'),rock(1800,1040,320,'A39480','BDAE98')]
    return o
def al_yasa():
    o,r=base(32,'B7B9D6','A6A8C8','6F7F6A','7F819E','9A9CB6')
    for x,w,h in ((280,520,220),(820,360,150),(1640,560,230)): o.append(hill(x,300,w,h,'8587A8','9FA1BE'))
    o+=[tree(1220,300,200,'5F7F6A','78967F'),rock(130,1030,280,'7F819E','9A9CB6'),rock(1800,1040,320,'7F819E','9A9CB6')]
    night(o,0.24)
    o.append(stars([(300,60,12),(560,110,10),(820,50,12),(1000,150,10),(1320,70,26),(1480,150,22),(1600,60,24),(1760,130,12),(1040,60,22)]))
    return o
def yunus():
    o,r=base(33,'E9DDB8','DDCD9E','A89A5A','C9A56A','D9B77E')
    o.append(rc(0,0,W,230,'4A7FE0'))
    o.append('<path d="M0 230 C160 200 320 260 480 230 C640 200 800 260 960 230 C1120 200 1280 260 1440 230 C1600 200 1760 260 1920 230 V180 H0 Z" fill="#4A7FE0"/>')
    o.append('<path d="M0 270 C160 240 320 300 480 270 C640 240 800 300 960 270 C1120 240 1280 300 1440 270 C1600 240 1760 300 1920 270 V230 C1760 260 1600 200 1440 230 C1280 260 1120 200 960 230 C800 260 640 200 480 230 C320 260 160 200 0 230 Z" fill="#B7CEF6" fill-opacity="0.7"/>')
    for x,y in ((200,70),(700,120),(1200,60),(1650,130)): o.append(rc(x,y,70,8,'7FA6EE',4))
    o.append(ship(520,200,220))
    o.append(el(960,610,340,125,'DCCB95')+el(960,610,310,105,'4A7FE0')+el(860,570,90,16,'7FA6EE'))
    o+=[palm(1560,330,230),palm(1740,320,190),bush(1380,330,200,'5FAE57','7DC46A'),palm(80,1060,360),palm(1850,1050,330)]
    return o
def zakariyya():
    o,r=base(34,'DCD3C4','CFC4B2','7F8F6A','A39A8C','BDB4A6')
    for y in (120,210,300):
        for x in range(0,1920,240): o.append(rc(x+ (120 if y==210 else 0),y,236,4,'C8BCA8'))
    o.append(arch(960,300,300,270))
    for x in (560,720,1200,1360): o.append(pillar(x,300,44,200,'E3D8C4','C9BCA4'))
    o+=[tree(260,300,230,'5C8F4B','78AA62'),tree(1660,300,230,'5C8F4B','78AA62'),tree(70,1040,330,'5C8F4B','78AA62'),tree(1860,1030,300,'5C8F4B','78AA62')]
    return o
def yahya():
    o,r=base(35,'BFD0A0','AEC28C','5C8F4B','A7ADB5','C6CBD2','FFFFFF')
    o.append(stream(110))
    for x,y,sz in ((200,300,230),(430,285,170),(760,300,210),(1160,295,190),(1460,300,230),(1740,285,180)): o.append(tree(x,y,sz,'6E8F45','8AA85B'))
    o+=[tree(70,1040,330,'6E8F45','8AA85B'),bush(1800,1070,440,'6E8F45','8AA85B')]
    return o
def isa():
    o,r=base(36,'E6D9A8','C9DDA0','5FAE57','C9A56A','D9B77E')
    o.append(stream(250,20,34))
    o+=[palm(960,300,290),palm(380,290,220),palm(620,300,180),palm(1320,295,200),palm(1600,300,240)]
    for dx,dy in ((-30,-150),(10,-140),(40,-156),(-8,-128)): o.append(el(960+dx,300+dy,9,12,'8A4B1A'))
    o+=[bush(200,300,220,'5FAE57','7DC46A'),bush(1800,300,200,'5FAE57','7DC46A'),palm(80,1060,360),palm(1850,1050,330)]
    return o
def muhammad():
    o,r=base(37,'DDE7C4','CADBB0','6FA45B','A7ADB5','C6CBD2','FFFFFF')
    for x,w,h in ((300,620,200),(980,520,160),(1640,640,210)): o.append(hill(x,300,w,h,'B9C9A6','CCD9BC'))
    o+=[palm(620,300,230),palm(760,290,180),palm(1300,300,230),palm(1180,288,170),palm(80,1060,360),palm(1850,1050,330)]
    return o
for f in (adam,idris,nuh,hud,salih,ibrahim,lut,ismail,ishaq,yaqub,yusuf,ayyub,shuayb,musa,harun,dhul_kifl,dawud,sulayman,ilyas,al_yasa,yunus,zakariyya,yahya,isa,muhammad):
    open(f'{out}/{f.__name__.replace("_","-")}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">'+''.join(f())+'</svg>')
print('ok')
