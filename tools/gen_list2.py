#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json, os
rows={t:tuple(v) for t,v in json.load(open("/tmp/rows1.json")).items()}
def add(t,c,l):
    t=t.strip().lower()
    if not t or len(t)<2: return
    if t in rows and rows[t][0]=="E": return
    rows[t]=(c,l)
def block(text,c,l):
    for line in text.split("\n"):
        line=line.strip()
        if not line: continue
        if " " in line: add(line,c,l)
        for t in line.split(): add(t,c,l)
# RUSSIAN (Cyrillic)
block("""трахаться трахнуть ебать ебля ебут выебу пизда пиздец хуй хуя член писька вагина вульва клитор
грудь сиськи сиська соски жопа задница анус сперма кончить кончает мастурбировать мастурбация дрочить дрочка
минет отсос сосать секс сексуальный порно порнуха порнография голый голая обнаженный обнаженная
возбужденный возбужденная шлюха проститутка оргия изнасилование насиловать педофил onlyfans
""","E","ru")
block("""сексуальный сексуальная соблазнительный чувственный эротика эротический похоть похотливый
возбужденный целовать поцелуй раздеваться обнажить
""","S","ru")
for t in ["хочу тебя трахнуть","отсоси мне","пришли нюдсы","голое фото","голые фото","анальный секс","оральный секс","порно видео"]:
    add(t,"E","ru")
# TURKISH
block("""sikmek sikis sikisiyorum siktir orospu kaltak yarrak penis amcik am vagina vulva klitoris
meme memesi göt anus sperm bosalmak mastürbasyon otuzbir seks seksüel porno pornograficiplak nudizm
çıplak azgin azmış sürtük fahişe orgi tecavüz pedofili onlyfans
""","E","tr")
block("""seksi seksi sensual erotik erotik şehvet şehvetli öpücük öpmek soyunmak
""","S","tr")
for t in ["seni sikmek istiyorum","yala bana","nudeleri gönder","çıplak fotoğraf","anal seks","oral seks","porno video"]:
    add(t,"E","tr")
# INDONESIAN / MALAY
block("""ngentot ngewe memek kontol penis vagina klitoris payudara tetek pantat anus sperma ngaceng masturbasi
colli coli seks seksual porno pornografi telanjang bugil nafsu birahi pelacur lonte pemerkosaan pedofili onlyfans
""","E","id")
block("""seksi sensual erotik erotis nafsu birahi cium mencium telanjang
""","S","id")
for t in ["aku mau ngentot","isap kontolku","kirim nude","foto bugil","foto telanjang","seks anal","seks oral","video porno"]:
    add(t,"E","id")
# ARABIC (script + translit)
block("""نيك نيكه كس طيز زب قضيب مهبل فرج بزاز ثدي حلمة مؤخرة شرج مني قذف استمناء جنس جنسي
اباحي اباحية بورن عاري عارية عري شهوة شهواني قحبة عاهرة جماعة اغتصاب بيدوفيلي onlyfans
""","E","ar")
block("""مثير مثيره شهواني جنسي قبله تقبيل تعري
""","S","ar")
for t in ["nayek","kos","teez","zob","sharmouta","sharmota","khabitha","jins","abahi","boron"]:
    add(t,"E","ar")
# HINDI (translit)
block("""chut chod chodna choda lund land penis vagina boob boobs gand gaand anus sperm mutthi muth
masturbation sex sexy porn nanga nangi nudes randi raand chinal balatkar pedophile onlyfans
""","E","hi")
block("""sexy sensual erotik garam horny chumma kiss nanga
""","S","hi")
for t in ["chodna hai","chut chahiye","lund choos","nudes bhejo","nangi photo","porn video"]:
    add(t,"E","hi")
# JAPANESE (romaji + kana/kanji)
block("""manko manko chimpo chinko penis vagina oppai chichi shiri anus seishi射精 mast masturbate
sex seksu porn porno hadaka rashi nyutai seiyoku kyokon rape goukan pedo onlyfans
""","E","ja")
block("""sexy sensual ero erotic kisu kiss hadaka
""","S","ja")
for t in ["まんこ","ちんこ","ちんぽ","おっぱい","射精","セックス","ポルノ","裸","レイプ","強姦","手コキ","フェラ","中出し","潮吹き"]:
    add(t,"E","ja")
# KOREAN (romaji + hangul)
block("""boji jamji penis vagina breast屁股 anus sperm masturbation sex porn nudes changnyeo ganggan pedo onlyfans
""","E","ko")
for t in ["보지","자지","섹스","포르노","야동","裸","강간","자위","사정","가슴","엉덩이"]:
    add(t,"E","ko")
block("""sexy sensual erotic kiss nudes
""","S","ko")
# CHINESE (pinyin + chars)
block("""zuoa性交 bi屄 jiiba鸡巴 penis vagina breast屁股 anus sperm masturbate sex porn nudes prostitute rape pedo onlyfans
""","E","zh")
for t in ["性交","做爱","鸡巴","阴茎","阴道","乳房","奶子","屁股","肛门","射精","手淫","口交","肛交","色情","裸体","裸照","强奸","妓女","潮吹","中出"]:
    add(t,"E","zh")
block("""性感 诱惑 色情 激情 接吻 裸
""","S","zh")
# Extra English slang / leet-friendly + solicitation templates to broaden coverage
block("""dyke tranny shemale ladyboy cock sucker cocksucker dickhead dickwad wanker tosser bellend
knob knobhead prick cunt twat fanny gash minge snatch Beaver bush pubes cameltoe camel toe
boner raging hardon hard on blue balls edging goon gooning sissy bimbo milf gilf cougar
jizz spunk load facial bukake felching queef queefing prolapse gape gaping
""","E","en")
block("""thirsty horney hawt sexx p0rn pr0n nud3s s3xy h0rny
""","S","en")
for t in ["want to fuck","wanna fuck","fuck me daddy","daddy fuck me","step bro","step sis","only fans",
 "fansly","manyvids","chaturbate","myfreecams","stripchat","bongacams","livejasmin","camsoda",
 "nudes trade","trade nudes","nudes swap","rate my dick","rate my pussy","rate my body",
 "selling content","sell content","premium snap","premium snapchat","snap premium","spicy snap",
 "leaked onlyfans","leaked fansly","leaked content","leaked tape","sex chat","sex call","sex cam",
 "nude chat","nude call","show boobs","show ass","show dick","show pussy","flash me","flash you"]:
    add(t,"E","en")
print("TOTAL rows:", len(rows))
# ---- outputs ----
os.makedirs("/home/user/repo", exist_ok=True)
items=sorted(rows.items())
tsv="".join(f"{t}\t{c}\t{l}\n" for t,(c,l) in items)
open("/home/user/repo/list.tsv","w").write(tsv)
# Java embedded data: chunked TSV string literals (<60KB each) to dodge the 64KB constant limit
def jesc(s):
    return s.replace("\\","\\\\").replace('"','\\"').replace("\n","\\n").replace("\t","\\t").replace("\r","")
chunks=[]; cur=""
for t,(c,l) in items:
    line=f"{t}\t{c}\t{l}\n"
    if len(cur.encode())+len(line.encode())>55000:
        chunks.append(cur); cur=""
    cur+=line
if cur: chunks.append(cur)
java="package app.morphe.extension.newx.pornfilter;\n/** Generated by tools/gen_list.py. TEXT ONLY. */\npublic final class LocalListData {\n"
for i,ch in enumerate(chunks):
    java+=f'  private static final String C{i} = "{jesc(ch)}";\n'
java+="  private LocalListData() {}\n  public static String tsv() {\n    StringBuilder b = new StringBuilder();\n"
for i in range(len(chunks)): java+=f"    b.append(C{i});\n"
java+="    return b.toString();\n  }\n  public static int entryCount() { return "+str(len(items))+"; }\n}\n"
os.makedirs("/home/user/repo/java/app/morphe/extension/newx/pornfilter", exist_ok=True)
open("/home/user/repo/java/app/morphe/extension/newx/pornfilter/LocalListData.java","w").write(java)
print("chunks:", len(chunks), "tsv bytes:", len(tsv.encode()))
