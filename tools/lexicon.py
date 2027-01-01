from pathlib import Path
from collections import defaultdict
from xml.etree import ElementTree
import re, unicodedata as ud, struct, shutil, hashlib, urllib.request as request

root=Path(__file__).resolve().parents[1]
b=root/'app/build/ime-check'
a=root/'app/src/main/assets'
b.mkdir(exist_ok=True,parents=True)
(a/'licenses').mkdir(exist_ok=True,parents=True)
urls={
 'pinyin':'https://raw.githubusercontent.com/mozillazg/pinyin-data/master/pinyin.txt',
 'pinyinlicense':'https://raw.githubusercontent.com/mozillazg/pinyin-data/master/LICENSE',
 'words':'https://raw.githubusercontent.com/fxsjy/jieba/master/jieba/dict.txt',
 'jlicense':'https://raw.githubusercontent.com/fxsjy/jieba/master/LICENSE',
 'phrases':'https://raw.githubusercontent.com/mozillazg/phrase-pinyin-data/master/pinyin.txt',
 'phrases-license':'https://raw.githubusercontent.com/mozillazg/phrase-pinyin-data/master/LICENSE',
 'emoji':'https://unicode.org/Public/emoji/16.0/emoji-test.txt',
 'cldr':'https://raw.githubusercontent.com/unicode-org/cldr/release-46/common/annotations/zh.xml',
 'en':'https://raw.githubusercontent.com/unicode-org/cldr/release-46/common/annotations/en.xml',
 'unicode-license':'https://www.unicode.org/license.txt'
}
lock=root/'tools/data.sha256'
expected=dict(x.split() for x in lock.read_text().splitlines()) if lock.exists() else {}
stamps=[]
for k,url in urls.items():
 p=b/k
 if not p.exists(): p.write_bytes(request.urlopen(url,timeout=50).read())
 digest=hashlib.sha256(p.read_bytes()).hexdigest()
 if expected and expected.get(k)!=digest:raise ValueError('Verify upstream revision: '+url)
 stamps.append(k+' '+digest)
 if 'license' in k:shutil.copyfile(p,a/'licenses'/(k+'.txt'))
if not expected:lock.write_text('\n'.join(stamps)+'\n')

def plain(x):
 return ''.join(c for c in ud.normalize('NFD',x.replace('ü','v').replace('ǖ','v').replace('ǘ','v').replace('ǚ','v').replace('ǜ','v')) if 'a'<=c<='z')

readings={}
for line in (b/'pinyin').read_text().splitlines():
 if not line.startswith('U+'):continue
 n,raw=line.split()[:2]
 c=chr(int(n[2:-1],16))
 if '\u3400'<=c<='\u9fff':readings[c]=list(dict.fromkeys(filter(None,map(plain,raw.split(',')))))
exceptions={}
for line in (b/'phrases').read_text().splitlines():
 if ': ' not in line or line.startswith('#'):continue
 w,r=line.split(': ',1)
 if len(w)==len(r.split()):exceptions.setdefault(w,[plain(x) for x in r.split()])

def sounds(w):return exceptions.get(w) or [readings.get(c,[''])[0] for c in w]
entries=defaultdict(dict)
counts={}
def put(k,w,n):
 if 0<len(k)<=36 and k.isascii() and k.isalpha():entries[k][w]=max(n,entries[k].get(w,0))
for line in (b/'words').read_text().splitlines():
 w,n,*_=line.split(); n=int(n)
 if not (1<=len(w)<=7 and all(readings.get(c) for c in w)):continue
 counts[w]=n
 if len(w)==1 or n<6:continue
 r=sounds(w)
 if all(r):put(''.join(r),w,n)
for c,r in readings.items():
 for j,k in enumerate(r):
  n=counts.get(c,1)
  put(k,c,n if not j else max(1,n//(160*j)))
  if k.startswith(('lv','nv')) and k.endswith('e'):put(k.replace('v','u'),c,n)
priority='''a啊 ai爱 an安 ba吧 bei被 bu不 cai才 chi吃 cuo错 da大 de的 diao掉 di地 dou都 fa发 gai该 ge个 guo国 ha哈 han汉 hao好 he和 hui会 ji几 jian见 jin今 le了 li里 lv绿 ma吗 mei没 men们 mi米 ming明 na那 ne呢 ni你 nin您 nv女 qi起 qing请 ren人 shi是 shuo说 ta他 tian天 wan玩 wei为 wo我 wu五 xi西 xian先 xiang想 xie谢 xing行 yao要 ye也 yi一 you有 zai在 zen怎 zhe这 zhong中 zi字 zuo做 nihao你好 nihaoma你好吗 nihaoshijie你好世界 ninhao您好 zaijian再见 zaoshanghao早上好 wanan晚安 zaima在吗 xiexie谢谢 xiexieni谢谢你 buhaoyisi不好意思 bukeqi不客气 haode好的 haoya好呀 meiguanxi没关系 shijie世界 zhongguo中国 zhongwen中文 zhongguoren中国人 zhongguorenmin中国人民 zhonghuarenmingongheguo中华人民共和国 pinyin拼音 shurufa输入法 jianpan键盘 pingguo苹果 shouji手机 ceshi测试 xiaoxi消息 weixin微信 anzhuo安卓 beijing北京 shanghai上海 chongqing重庆 yinhang银行 xian西安 xihuan喜欢 woai我爱 woaini我爱你 woaizhongguo我爱中国 woxihuan我喜欢 woxihuanni我喜欢你 woxiang我想 woshi我是 women我们 jintian今天 mingtian明天 tianqi天气 jintiantianqi今天天气 jintiantianqihenhao今天天气很好 tianqihenhao天气很好 chifan吃饭 chifanlema吃饭了吗 keyi可以 keyima可以吗 zenme怎么 shenme什么 shenmeshihou什么时候 nizaiganma你在干嘛 nizaiganshenme你在干什么 zhongwenshurufa中文输入法 shengrikuaile生日快乐 xinniankuaile新年快乐 haha哈哈 hahaha哈哈哈 en嗯 xuexi学习 gongzuo工作 jiayou加油'''
for k,w in re.findall('([a-z]+)([^a-z ]+)',priority):put(k,w,2000000 if w!='西安' else 28000)
for k,w in [('nh','你好'),('zg','中国'),('wx','微信'),('xiex','谢谢'),('bj','北京'),('wsm','为什么'),('zj','再见'),('sj','手机'),('shrf','输入法'),('wcn','未成年')]:put(k,w,8000)
ordered=sorted(entries)
body=bytearray(); offsets=[]
for k in ordered:
 offsets.append(len(body));body.extend(k.encode()+b'\0')
 for w,n in sorted(entries[k].items(),key=lambda x:-x[1])[:180]:body.extend(struct.pack('>I',n)+w.encode()+b'\0')
offsets.append(len(body))
(a/'pinyin.bin').write_bytes(struct.pack('>I',len(ordered))+struct.pack('>'+str(len(offsets))+'I',*offsets)+body)
print('Pinyin',len(ordered),sum(min(180,len(v)) for v in entries.values()),len(body))

def norm(s):return s.replace('\ufe0f','')
keys=defaultdict(list)
for path in ('cldr','en'):
 for x in ElementTree.parse(b/path).iter('annotation'):
  if x.text and x.get('cp'):keys[norm(x.get('cp'))].extend(x.text.lower().split(' | '))
groups={'Smileys & Emotion':1,'People & Body':1,'Animals & Nature':2,'Food & Drink':3,'Activities':4,'Travel & Places':5,'Objects':6,'Symbols':7,'Flags':8}
records=[]; family=defaultdict(list); group=0
for line in (b/'emoji').read_text().splitlines():
 if line.startswith('# group: '):group=groups.get(line[9:]);continue
 if not group or '; fully-qualified' not in line:continue
 value=''.join(chr(int(i,16)) for i in line.split(';')[0].split());base=re.sub('[🏻-🏿]','',value)
 if base!=value:family[norm(base)].append(value);continue
 words=keys[norm(value)]+[line.split(' E',1)[-1].split(' ',1)[-1].lower()]
 py=[''.join(sounds(w)) for w in words if re.search('[一-龥]',w)]
 records.append((group,value,' '.join(dict.fromkeys(words+py))))
with (a/'emoji.tsv').open('w',encoding='utf8') as out:
 for g,e,s in records:print(g,e,s,' '.join(family[norm(e)][:5]),sep='\t',file=out)
print('Emoji',len(records),len(family),[sum(x[0]==g for x in records) for g in range(1,9)])
