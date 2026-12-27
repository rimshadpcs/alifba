import subprocess
def raw(p,w,h): 
    b=subprocess.run(['ffmpeg','-v','error','-i',p,'-f','rawvideo','-pix_fmt','rgb24','-'],capture_output=True).stdout; assert len(b)==w*h*3,(p,len(b)); return lambda x,y:tuple(b[(y*w+x)*3:(y*w+x)*3+3])
hx=lambda c:tuple(int(c[i:i+2],16) for i in(1,3,5)); d=lambda a,b:max(abs(p-q) for p,q in zip(a,b))
r=raw('new/room.webp',1920,1080); worst={}
for side,x in(('left',1),('right',1918)):
    for n,c,ys in(('wall','#F6EAD6',range(4,556,8)),('lower wall','#EEDEC4',range(566,822,8)),('floor','#CD9E6C',[844+48*k for k in range(5)]+[1070]),('board line','#B88858',[860+48*k for k in range(5)]),('floor line','#2B2B33',[830])): worst[side,n]=max(d(r(x,y),hx(c)) for y in ys)
print('room edge, largest colour step from the app bands:',worst); print('cord at top',r(960,2))
g=raw('new/globe_lights.webp',1200,600); print('globe seam, largest step:',max(d(g(0,y),g(1199,y)) for y in range(600)))
for p in[(204,180),(264,270),(312,372),(300,480),(576,132),(612,288),(624,396),(756,150),(864,180),(936,252),(816,240),(1020,420),(528,180)]:
    c=g(*p); print(p,'LAND' if c[2]<c[1] or min(c)>200 else 'SEA',c)
