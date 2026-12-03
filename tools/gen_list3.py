#!/usr/bin/env python3
# -*- coding: utf-8 -*-
import json, os, itertools
rows={t:tuple(v) for t,v in json.load(open("/tmp/rows1.json")).items()}
# reload stage2 additions by re-running gen_list2 logic minimally: instead, load existing list.tsv
for line in open("/home/user/repo/list.tsv"):
    p=line.rstrip("\n").split("\t")
    if len(p)>=3: rows[p[0]]=(p[1],p[2])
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

# Big additional English explicit slang / anatomy / acts
block("""bang banging shag shagging root rooting screw screwing hump humping boff bonk bonking
knob knobbing shaft shafting ream reaming ram ramming slam slamming drill drilling plow plowing
spunk spunking jizz jizzing load loads facial facials pearl necklace dirty sanchez
felch felching queef queefing gape gaping prolapse fisting fist anal analingus
clit clitty dickhead dickwad cockhead cock sucker cocksucker cunt twat gash minge snatch
beaver bush pubes cameltoe labia lips clit hood clitoral gspot prostate
boner hardon raging stiff chubby semi wood morning wood blue balls edging goon gooning
sissy bimbo milf gilf cougar cub twink bear otter daddy boy pussy boy
slut whore ho hoe tramp tart floozy jezebel strumpet harlot concubine mistress
brothel whorehouse cathouse massage parlor glory hole gloryhole
strapon strap on pegging peg rimjob rimming toss salad tossed salad
cumshot cum shot creampie cream pie internal creampie breeding breed
squirt squirting female ejaculation ejaculation ejaculate
nude nudie nudies naked nekkid bare skin birthday suit au naturel
strip stripping stripper strippers striptease lapdance lap dance pole dance
porn pornstar pornhub xhamster xnxx youporn redtube tube8 spankbang eporner
onlyfans fansly manyvids chaturbate myfreecams stripchat bongacams livejasmin camsoda
hentai tentacles ahegao ecchi doujin doujinshi jav gravure idol
sex sexual sexuality intercourse coitus fornication adultery
masturbate masturbation masturbator masturbatory onanism
dildo vibrator buttplug fleshlight cockring cock ring ballgag gag bdsm bondage discipline
dominant submissive dom sub switch sadism masochism sadomasochism fetish kink
orgasm orgasmic climax climaxes post orgasm
prostitute prostitution escort escorts hooker hookers callgirl callboy gigolo
pimp pimping pandering solicitation soliciting
rape rapist molest molester molestation abuse noncon nonconsensual incest
pedophile pedophilia paedophile hebephile ephebophile minor underage child porn cp
bestiality zoophilia necrophilia scat coprophilia urophilia watersports golden shower
""","E","en")
# English suggestive expansion
block("""sexy sexified sexpot vixen vamp minx tease teasing flirt flirting flirtatious
seduce seducing seduction seductive sultry smoldering steamy spicy saucy racy risqué risque
suggestive innuendo double entendre lewd lascivious libidinous prurient salacious
horny aroused turned on titillated titillating frisky randy amorous
booty ass butt bum buns cheeks backside rear derriere tush tushy
thicc thick curvy voluptuous buxom stacked busty bodacious
cleavage cleav cleav sideboob underboob boobage decolletage
naughty kinky freaky wild adventurous experimental
hookup hookups fwb situationship sneaky link sneakylink
makeout making out snog snogging necking canoodling
undress undressing disrobe disrobing strip tease
babe babes babe hottie smoke show ten dime piece
sugar daddy sugar baby sugar mommy sugar momma
thirst trap thirsttrap trap
wet dream wet dreams nocturnal emission
morning wood boner erection hard stiff
""","S","en")
# verb morphology EN
for v in ["bang","shag","screw","hump","bonk","knob","shaft","ream","ram","slam","drill","plow","spunk","jizz","felch","queef","gape","fist","strip","squirt","breed","peg","rim"]:
    for s in ["s","ed","ing","er"]: add(v+s,"E","en")
for w in ["sexy","seductive","sultry","steamy","spicy","saucy","racy","lewd","horny","frisky","randy","amorous","naughty","kinky","freaky","buxom","busty","voluptuous"]:
    for s in ["ly","ness","ier","iest"]: add(w+s,"S","en")

# Combinatorial explicit phrase templates (EN)
verbs=["fuck","suck","lick","ride","pound","breed","ream","slam","drill","plow","bang","shag","screw","hump","finger","fist","spank","choke","cum on","cum in","jizz on","spit on","pee on"]
objs=["me","you","my dick","my cock","my pussy","my ass","your ass","your pussy","your dick","your tits","your body","me hard","you hard","me daddy","me baby","my face","my mouth","my tits","my hole","my cunt"]
for v,o in itertools.product(verbs,objs):
    add(v+" "+o,"E","en")
for pre in ["i want to","i wanna","lets","let me","can i","i will","im gonna","i need to","want to","gonna"]:
    for v in ["fuck you","suck you","lick you","ride you","pound you","breed you","fuck me","suck me","lick me","ride me","pound me"]:
        add(pre+" "+v,"E","en")
# send-nudes variants EN
for pre in ["send","send me","show me","give me","drop","share","post","dm me","text me"]:
    for o in ["nudes","nude","nude pics","nude photos","naked pics","naked photos","your nudes","your body","dick pics","pussy pics","titty pics","ass pics"]:
        add(pre+" "+o,"E","en")

# Per-language send-nudes / solicitation / act phrases
lang_phrases={
 "es":["manda nudes","envia nudes","envia desnudos","manda fotos desnudas","quiero verte desnuda","quiero verte desnudo","chupamela","mamamela","follame","follame duro","quiero follarte","te follo","sexo anal","sexo oral","sexo vaginal","video porno","actriz porno","estrella porno","mi onlyfans","vendo nudes","vendo contenido"],
 "pt":["manda nudes","envia nudes","manda fotos peladas","quero te ver pelada","chupa meu pau","me fode","me fode forte","quero te foder","te fodo","sexo anal","sexo oral","sexo vaginal","video porno","atriz porno","meu onlyfans","vendo nudes","vendo conteudo"],
 "fr":["envoie des nudes","envoie nudes","photo nue","photos nues","je veux te voir nue","suce moi","baise moi","baise moi fort","je veux te baiser","je te baise","sexe anal","sexe oral","sexe vaginal","video porno","actrice porno","mon onlyfans","je vends des nudes"],
 "de":["schick nudes","schick mir nudes","nacktbild","nacktbilder","ich will dich nackt sehen","blas mir","fick mich","fick mich hart","ich will dich ficken","ich fick dich","analverkehr","oralverkehr","vaginalverkehr","pornovideo","pornodarstellerin","mein onlyfans","verkaufe nudes"],
 "it":["manda nudes","invia nudes","foto nuda","foto nude","voglio vederti nuda","succhiamelo","scopami","scopami forte","voglio scoparti","ti scopo","sesso anale","sesso orale","sesso vaginale","video porno","attrice porno","mio onlyfans","vendo nudes"],
 "ru":["пришли нюдсы","отправь нюдсы","голое фото","голые фото","хочу видеть тебя голой","отсоси мне","трахни меня","трахни меня жестко","хочу тебя трахнуть","я тебя трахну","анальный секс","оральный секс","вагинальный секс","порно видео","порно актриса","мой онлифанс","продаю нюдсы"],
 "tr":["nude gönder","nudeleri gönder","çıplak fotoğraf","çıplak fotoğraflar","seni çıplak görmek istiyorum","yala bana","sik beni","sert sik beni","seni sikmek istiyorum","seni sikerim","anal seks","oral seks","vajinal seks","porno video","porno yıldızı","onlyfans hesabım","nude satıyorum"],
 "id":["kirim nude","kirim nudes","foto bugil","foto telanjang","aku mau lihat kamu telanjang","isap kontolku","entot aku","entot aku keras","aku mau ngentot kamu","aku entot kamu","seks anal","seks oral","seks vaginal","video porno","bintang porno","onlyfans ku","jual nude"],
}
for l,phr in lang_phrases.items():
    for p in phr: add(p,"E",l)

print("TOTAL rows:", len(rows))
items=sorted(rows.items())
tsv="".join(f"{t}\t{c}\t{l}\n" for t,(c,l) in items)
open("/home/user/repo/list.tsv","w").write(tsv)
def jesc(s): return s.replace("\\","\\\\").replace('"','\\"').replace("\n","\\n").replace("\t","\\t").replace("\r","")
chunks=[]; cur=""
for t,(c,l) in items:
    line=f"{t}\t{c}\t{l}\n"
    if len(cur.encode())+len(line.encode())>55000: chunks.append(cur); cur=""
    cur+=line
if cur: chunks.append(cur)
java="package app.morphe.extension.newx.pornfilter;\n/** Generated by tools/gen_list.py. TEXT ONLY. */\npublic final class LocalListData {\n"
for i,ch in enumerate(chunks): java+=f'  private static final String C{i} = "{jesc(ch)}";\n'
java+="  private LocalListData() {}\n  public static String tsv() {\n    StringBuilder b = new StringBuilder();\n"
for i in range(len(chunks)): java+=f"    b.append(C{i});\n"
java+="    return b.toString();\n  }\n  public static int entryCount() { return "+str(len(items))+"; }\n}\n"
open("/home/user/repo/java/app/morphe/extension/newx/pornfilter/LocalListData.java","w").write(java)
print("chunks:", len(chunks), "tsv bytes:", len(tsv.encode()), "E:", sum(1 for _,(c,_) in items if c=="E"), "S:", sum(1 for _,(c,_) in items if c=="S"))
