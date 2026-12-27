# png/{land}_{layer}.png (2520x1480, x -600..1920, y -200..1280) -> out/land_{land}_{layer}.webp
# sky: x 0..1920, y -200..640. far: whole width, down to y 600. front: whole width, down to y 1280. Empty rows above are cut.
from PIL import Image,ImageChops
import glob,os,sys,subprocess
tot=0; mem=[]
a,b=map(int,sys.argv[1:]);
for f in sorted(glob.glob('png/*_sky.png'))[a:b]:
    n=os.path.basename(f)[:-8]; m=0; row=[]
    for l in ('sky','far','front'):
        i=Image.open(f'png/{n}_{l}.png').convert('RGBA'); assert i.size==(2520,1480)
        if l=='sky': i=i.crop((600,0,2520,840)); lo=i.getchannel('A').getextrema()[0]; assert lo==255,(n,l,lo); i=i.convert('RGB')
        else:
            bot=800 if l=='far' else 1480; i=i.crop((0,0,2520,bot))
            if l=='front': lo=i.crop((0,780,2520,1480)).getchannel('A').getextrema()[0]; assert lo==255,(n,'hole in the ground',lo)
            top=i.getchannel('A').point(lambda v:255 if v>2 else 0).getbbox()[1]; i=i.crop((0,top//2*2,2520,bot))
        o=f'out/land_{n}_{l}.webp'; i.save(f't{a}.png'); subprocess.run(['cwebp','-quiet','-q','90','-alpha_q','100','-m','6','-sharp_yuv',f't{a}.png','-o',o],check=True)
        tot+=os.path.getsize(o); m+=i.size[0]*i.size[1]*4; row.append(f'{l} {i.size[1]}')
    mem.append(m); print(n,row,round(m/1e6,1),'MB in memory')
print(round(tot/1e6,2),'MB of files; biggest land',round(max(mem)/1e6,1))
