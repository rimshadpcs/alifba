# writes svg/ (every picture the apps bundle) and the pages Chrome draws them from
import os,animals,objects,places,parts
A={**animals.C,**objects.C,**places.C}
for n in ('lantern_marker','balance_scale'): A.pop(n)
ALL={**A,**parts.P}; assert len(ALL)==len(A)+len(parts.P)
os.makedirs('svg',exist_ok=True); os.makedirs('tmp',exist_ok=True); L=[]
for n,s in ALL.items():
    z=512 if n in parts.P or n in('eleven_stars','ant_nest','kaaba_frame','armour_frame') else 384
    open(f'svg/{n}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">{s}</svg>')
    open(f'tmp/{n}.html','w').write(f"<body style='margin:0;background:transparent'><img src='{os.getcwd()}/svg/{n}.svg' width={z} height={z} style='display:block'>"); L.append(f'tmp/{n}.html,tmp/{n}.png,{z},{z},t')
open('tmp/list','w').write('\n'.join(L)); print(len(A),'pictures',len(parts.P),'parts')
