from pathlib import Path
from struct import pack,unpack_from
from collections import defaultdict
root=Path(__file__).resolve().parents[1]/'app/src/main/assets'
abc=b'abcdefghijklmnopqrstuvwxyz'
digits=bytes.maketrans(abc,b'22233344455566677778889999')
ice=(root/'ice.lex').read_bytes()
wet=(root/"wetype.lex").read_bytes()
base=(root/'pinyin.bin').read_bytes()
def keys(b,start):
 n=unpack_from('>I',b,start)[0]
 off=start+8+4*n
 for i in range(n):
  p=off+unpack_from('>I',b,start+4+i*4)[0]
  end=b.index(0,p)
  key=b[p:end]
  if not key.isalpha() or not key.islower():continue
  score=unpack_from('>I',b,end+1)[0]
  yield key,score
with (root/'nine.lex').open('wb') as out:
 for abbr in (False,True):
  table=defaultdict(dict)
  for data,start in ([(v,8+unpack_from(">I",v)[0]) for v in (ice,wet)] if abbr else [(ice,4),(base,0),(wet,4)]):
   for key,f in keys(data,start):
    items=table[key.translate(digits)]
    items[key]=max(f,items.get(key,0))
  body=bytearray();indices=[]
  for k in sorted(table):
   indices.append(len(body));body.extend(k+bytes(1))
   for code,freq in sorted(table[k].items(),key=lambda a:-a[1])[:50]:body.extend(pack('>I',freq)+code+bytes(1))
  indices.append(len(body));out.write(pack('>II',8+len(table)*4+len(body),len(table)));out.write(pack('>'+str(len(indices))+'I',*indices));out.write(body);print(abbr,len(table),len(body),flush=True)
  del table,body,indices
