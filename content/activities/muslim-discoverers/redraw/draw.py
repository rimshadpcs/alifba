# draws the street's pictures and the buildings into new/svg
import json,sys,kit,street,buildings
z=json.load(open('size.json'))
for n,(fn,w,h) in street.PIC.items(): kit.write(n,fn(),w,h); z[n]=(w,h)
for n,fn in buildings.B.items(): kit.write(n,fn(),600,700); z[n]=(600,700)
json.dump(z,open('size.json','w'))
