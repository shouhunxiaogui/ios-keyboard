from pathlib import Path
from collections import Counter
import shutil
root=Path(__file__).resolve().parent
assets=root.parent/'app/src/main/assets'
weights=Counter()
with (root/'base.dict.yaml').open(encoding='utf-8') as f:
    for line in f:
        parts=line.rstrip().split('\t')
        if len(parts)<3 or not parts[2].isdigit():continue
        w=min(1000000,int(parts[2]))
        for c in parts[0]:weights[c]+=w
for i,c in enumerate('的一是在不了有人我他这中大来上个国到说们为子和你地出道也时年得就那要下以生会自着去之过家学对可她里后小么心多天而能好都然没日于起还发成事只作当想看文无开手十用主行方又如前所本见经头面公同三已老从动两长知民样现分将外但身些与高意进把法全实回二理美点月明水其话白关问最新名王木口山爱'):
    weights[c]+=1000000000-i*3000000
entries=set()
for line in (root/'stroke.dict.yaml').read_text().splitlines():
    fields=line.split('\t')
    if len(fields)<2:continue
    c,seq=fields[:2]
    if len(c)==1 and seq and set(seq)<=set('hspnz'):
        entries.add((c,seq))
with (assets/'stroke.lex').open('wb') as f:
    for c,seq in sorted(entries,key=lambda p:(-weights[p[0]],not ('一'<=p[0]<='鿿'),len(p[1]),p)):
        f.write(bytes([len(seq)])+ord(c).to_bytes(3,'big')+seq.encode('ascii'))
shutil.copyfile(root/'stroke.LICENSE',assets/'licenses/rime-stroke.LICENSE')
(assets/'licenses/rime-stroke.txt').write_text('https://github.com/rime/rime-stroke\nLGPL-3.0\n'+(root/'stroke.dict.yaml').read_text().split('---')[0].replace('# ','').replace('#','')+'\n由 dictionary-source/strokes.py 转换，按本地字频重排，源表及转换程序随源码提供。\n')
print(len(entries),max(len(x[1]) for x in entries))
