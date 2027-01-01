from PIL import Image,ImageChops,ImageStat
from pathlib import Path
import json,hashlib,sys
x=Path(__file__).parent
ref=[251,245,239,222,227,221,225,223,223,222,222,222,221,221,221,220,220,220,220,220,220,220,220,218,218,219]
checks=[]
for name in ['reference','clear','dark']:
 for r in [0,48,82,108]:
  im=Image.open(x/f'rim-{r}-{name}.png').convert('L')
  w,h=im.size
  base=im.getpixel((w//2,h//2))
  levels=[im.getpixel((w//2,y)) for y in range(len(ref))]
  worst=max(max(im.crop((180,y,w-180,y+1)).getextrema())-min(im.crop((180,y,w-180,y+1)).getextrema()) for y in range(36))
  side=max(abs(i-base) for edge in (im.crop((0,180,24,750)),im.crop((w-24,180,w,750))) for i in edge.getextrema())
  assert side==0 and worst<=1,(side,worst)
  assert im.crop((220,100,w-220,h-110)).getextrema()==(base,base)
  row=dict(style=name,radius=r,sideChange=side,topHorizontalRange=worst)
  if name=='reference':
   error=sum(abs(p-q) for p,q in zip(ref,levels))/len(ref)
   print(name,r,levels,round(error,2),side,worst)
   assert error<=3.0 and levels[0]>=246 and levels[2]>=232 and levels[5]<230
   row.update(meanError=error,top=levels)
  checks.append(row)
(x/'pixelcheck.json').write_text(json.dumps(dict(renderer='Skia CPU plate only; no live window or keys',samples=checks,referenceTop=ref,shaderHash=hashlib.sha256((x/'rim.sksl').read_bytes()).hexdigest()),indent=2))
