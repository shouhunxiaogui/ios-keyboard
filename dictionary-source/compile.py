from pathlib import Path
import re,struct,collections,itertools,heapq
root=Path(__file__).resolve().parent
dest=root.parent/'app/src/main/assets/ice.lex'
words=[]
for line in (root/'base.dict.yaml').open(encoding='utf8'):
 cols=line.rstrip().split('\t')
 if len(cols)<3:continue
 word,py,f=cols[:3]
 if not f.isdigit() or not re.fullmatch('[一-鿿]{2,10}',word):continue
 sy=py.lower().split()
 if len(word)!=len(sy) or not all(re.fullmatch('[a-z]+',x) for x in sy):continue
 words.append((word,sy,max(1,int(f))))
words.sort(key=lambda x:-x[2])
print('source',len(words),flush=True)
with dest.open('wb') as out:
 for mode in ['full','abbr','prefix','next','prior']:
  table=collections.defaultdict(list)
  def add(key,w,f,cap):
   bucket=table[key]
   if len(bucket)<cap:bucket.append((w,f))
  for w,sy,f in words:
   code=''.join(sy)
   if mode=='full':add(code,w,f,60)
   elif mode=='abbr' and f>=6:
    ini=''.join(x[0] for x in sy)
    add(ini,w,f,45)
    if f>180 and len(sy)<=5:
     add(sy[0]+ini[1:],w,f,18)
     add(ini[0]+''.join(sy[1:]),w,f,18)
   elif mode=='prefix' and f>=90:
    for i in range(1,min(9,len(code))):add(code[:i],w,f,28)
   elif mode=='next' and f>=8:
    for i in range(1,min(len(w),5)):add(w[:i].encode().hex(),w[i:],f,36)
   elif mode=='prior' and f>=55:
    for i in range(max(1,len(w)-2),len(w)):add(w[i:].encode().hex(),w[:i],f,16)
  body=bytearray();offsets=[];count=0
  for key,vals in sorted(table.items()):
   offsets.append(len(body));body.extend(key.encode()+bytes(1));seen=set()
   for w,f in vals:
    if w in seen:continue
    seen.add(w);body.extend(struct.pack('>I',f)+w.encode()+bytes(1));count+=1
  offsets.append(len(body));out.write(struct.pack('>II',8+len(table)*4+len(body),len(table)));out.write(struct.pack('>'+str(len(offsets))+'I',*offsets));out.write(body);print(mode,len(table),count,len(body),flush=True)
  del table,offsets,body
print('size',dest.stat().st_size)
