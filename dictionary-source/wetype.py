from pathlib import Path
from collections import defaultdict,Counter
import os,sys,struct,re,unicodedata,zipfile,json,hashlib
root=Path(__file__).resolve().parents[1]
a=root/'app/src/main/assets'
source=root/'app/build/ime-check'
with zipfile.ZipFile(sys.argv[1]) as apk:
 data=apk.read('assets/config/beta/bwcn.bin')
assert len(data)==27959532
u=lambda p:struct.unpack_from('<I',data,p)[0]
start=12924404
assert u(start)==2147483649 and u(start+4)==230958
readings={}
phrases={}
known={}
def plain(s):return ''.join(c for c in unicodedata.normalize('NFD',s.translate(str.maketrans('üǖǘǚǜ','vvvvv'))) if 'a'<=c<='z')
for line in (source/'pinyin').open():
 if line.startswith('U+'):
  n,s=line.split()[:2];readings[chr(int(n[2:-1],16))]=plain(s.split(',')[0])
for line in (source/'phrases').open():
 if ': ' in line and not line.startswith('#'):
  w,py=line.strip().split(': ',1)
  if len(w)==len(py.split()):phrases.setdefault(w,tuple(map(plain,py.split())))
for line in (root/'dictionary-source/base.dict.yaml').open():
 parts=line.strip().split('\t')
 if len(parts)<3 or not parts[2].isdigit():continue
 word,sy,f=parts[:3];sy=tuple(sy.split());f=int(f)
 if len(sy)==len(word) and f>known.get(word,0) and all(re.fullmatch('[a-z]+',s) for s in sy):
  known[word]=f;phrases[word]=sy
for line in (source/'words').open():
 w,f,*_=line.split();known[w]=max(known.get(w,0),int(f))
def records():
 for i in range(u(start+4)):
  p=start+u(start+8+i*4);n=u(p);base=p+4+6*n;prev=base
  assert n<5000 and base<=len(data)
  for j in range(n):
   end=base+struct.unpack_from('<H',data,p+4+4*n+j*2)[0]
   assert prev<=end<=len(data)
   yield data[prev:end];prev=end
  if i+1<u(start+4):assert prev==start+u(start+12+i*4)
words={}
for v in records():
 if len(v)<9 or v[0]!=80 or not 2<=v[2]<=16:continue
 length=v[2];p=3;buf=bytearray()
 for j in range(length):
  if j%4==2:p+=1
  buf.extend(v[p:p+2]);p+=2
 w=buf.decode('utf-16-le','replace')
 if not re.fullmatch('[一-鿿]{2,16}',w) or len(w)!=length:continue
 sy=phrases.get(w) or tuple(readings.get(c,'') for c in w)
 if not all(sy) or len(''.join(sy))>48:continue
 hint=sum(min(50000,known.get(w[j:j+2],0)) for j in range(len(w)-1))//max(1,len(w)-1)
 f=max(20,min(150000,known.get(w,0)),min(2500,round(hint**.7)))
 if w not in words or words[w][1]<f:words[w]=(sy,f)
ordered=sorted(words.items(),key=lambda x:-x[1][1]);print('valid',len(words),flush=True)
stats={'source':'Miku 输入法_Miku！.apk / assets/config/beta/bwcn.bin','sha256':hashlib.sha256(data).hexdigest(),'words':len(words),'new':sum(w not in known for w in words),'sizes':dict(Counter(map(len,words))),'tables':{}}
del data,known,phrases,words
with (a/'wetype.lex').open('wb') as out:
 for mode in ['full','initials','prefix','next']:
  table=defaultdict(list)
  def add(code,w,f,cap):
   if len(table[code])<cap:table[code].append((w,f))
  for w,(sy,f) in ordered:
   code=''.join(sy)
   if mode=='full':add(code,w,f,120)
   if mode=='initials':add(''.join(s[0] for s in sy),w,f,24)
   if mode=='prefix' and (f>=300 or len(w)<=3):
    for n in range(3,min(7,len(code))):add(code[:n],w,f,10)
   if mode=='next':
    for n in range(1,min(5,len(w))):
     if len(w)-n<=6:add(w[:n].encode().hex(),w[n:],f,16)
  offsets=[];body=bytearray();count=0
  for key in sorted(table):
   offsets.append(len(body));body.extend(key.encode()+bytes(1))
   for word,f in table[key]:body.extend(struct.pack('>I',f)+word.encode()+bytes(1));count+=1
  offsets.append(len(body));out.write(struct.pack('>II',8+4*len(table)+len(body),len(table)));out.write(struct.pack('>'+str(len(offsets))+'I',*offsets));out.write(body)
  stats['tables'][mode]=[len(table),count];print(mode,len(table),count,len(body),flush=True);del table,offsets,body
(root/'dictionary-source/wetype.json').write_text(json.dumps(stats,ensure_ascii=False,indent=2))
