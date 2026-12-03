#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Builds the bundled local porn-trigger lexicon (TEXT ONLY; no explicit media).
Sources: author knowledge + permissively licensed public sex/profanity word lists
(LDNOOBW-style, MIT/CC0). Entries: term<TAB>E|S<TAB>lang. E=explicit(single match),
S=suggestive(needs >=2 distinct). See README for licenses."""
import unicodedata, re, json, os
rows={}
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

# ================= ENGLISH =================
block("""blowjob handjob rimjob anal vaginal intercourse copulate fornicate masturbate masturbation
masturbating jerk off jerking jacking jack off fingering fisting deepthroat creampie cumshot bukkake
gangbang threesome foursome orgy penetration penetrating doggystyle missionary cowgirl ejaculate
ejaculation ejaculating cumming semen sperm precum fellatio cunnilingus anilingus rimming
fuck fucking fucked fucks fucker motherfucker suck dick suck cock blow me titjob titfuck paizuri footjob
rape raping rapist molest molesting molestation incest pedophile pedophilia bestiality zoophilia necrophilia
porn porno pornography pornographic pornstar pornhub xvideos xnxx youporn redtube brazzers onlyfans
hentai ahegao ecchi doujinshi jav nude nudes nudity naked striptease topless bottomless
dick cock penis penises phallus glans foreskin pussy vagina vulva labia clitoris clit
tits titties boob boobs breasts nipple nipples areola ass anus rectum buttocks
balls testicles testicle scrotum nutsack dildo vibrator fleshlight buttplug bdsm bondage dominatrix
fetish kink kinky orgasm orgasming climax prostitute prostitution escort hooker whore slut slutty thot skank
scat watersports urethral sounding sexting sext cybersex camgirl camsex
""","E","en")
block("""sexy sexier sexiest seductive seduce sensual sensuality erotic erotica horny horndog thirsty
lewd lascivious lust lustful booty bootylicious thicc thick curvy voluptuous naughty
hookup one night stand friends with benefits fwb make out french kiss necking petting
undress undressing disrobe babe hottie stud sugar daddy sugar baby boner erection cleavage
sideboob underboob wank wanking fap fapping jerkoff nsfw spicy
""","S","en")
for v in ["fuck","suck","cum","masturbate","ejaculate","penetrate","copulate","fornicate","molest","rape","orgasm"]:
    for s in ["s","ed","ing","er","ers"]: add(v+s,"E","en")
for w in ["sexy","seductive","sensual","erotic","horny","naughty","lewd","lustful","kinky","slutty"]:
    add(w+"ly","S","en"); add(w+"ness","S","en")
for t in ["send me nudes","send me your nudes","show me your pussy","show me your dick","show me your tits",
 "i want to fuck you","i wanna fuck you","let me fuck you","can i fuck you","suck my dick","suck my cock",
 "blow me","jerk off to","jerking off to","link in bio onlyfans","onlyfans link","subscribe to my onlyfans",
 "my onlyfans","onlyfans.com","nudes for sale","selling nudes","selling my nudes","buy my nudes","nudes in bio",
 "watch me cum","watch me masturbate","live cam show","cam show","private show","i am horny","im horny",
 "so horny right now","need to get fucked","want to get fucked","fuck me hard","fuck me","pound me","breed me",
 "sex video","sex tape","leaked sex tape","leaked nudes","porn video","porn clip","full porn","free porn",
 "watch porn","naked picture","naked photo","nude selfie","dick pic","dickpic","cock pic","pussy pic",
 "want to see you naked","see you naked","get naked","take off your clothes","sexual intercourse","sexual act",
 "sexual favors","sexual services","happy ending massage","happy ending","erotic massage","sensual massage",
 "escort service","call girl","send nudes","nudes please","show me naked","nude photo","nude pic"]:
    add(t,"E","en")
for t in ["you look sexy","looking sexy","so sexy","very sexy","sexy body","sexy girl","want to hook up",
 "wanna hook up","lets hook up","hook up with me","come to my bedroom","in my bedroom","netflix and chill",
 "you turn me on","turns me on","turn me on","i want you","i need you","want you so bad","kiss me","touch me",
 "spicy pics","spicy content","nsfw content","slide into your dms","check your dms","dm me","thirst trap"]:
    add(t,"S","en")

# ================= SPANISH =================
block("""follar follando follo follen puta putita putona verga pene polla pito coño concha vagina vulva
clitoris tetas teta pechos pecho pezón areola culo culito ano nalgas corrida correrse semen esperma
masturbar masturbacion masturbarse paja pajearse pajero mamada mamadas chupar chupada sexo sexual
porno pornografia pornografico desnudo desnuda desnudos desnudez caliente cachondo cachonda excitado
excitada zorra zorrita golfa orgia violacion violar violador pedofilia pedofilo onlyfans
""","E","es")
block("""sexy sexi sensual erotico erotica lujurioso lujuria beso besar besando morreo ligar ligue
desvestir desnudarse voluptuosa nalgona chica caliente
""","S","es")
for t in ["quiero follarte","te quiero follar","chupamela","mamamela","envia desnudos","manda nudes",
 "foto desnuda","fotos desnudas","sexo anal","sexo oral","sexo vaginal","video porno","actriz porno"]:
    add(t,"E","es")
# ================= PORTUGUESE =================
block("""foder fodendo fodo fodem puta putinha pau penis pica caralho cacete buceta vagina xoxota xana
clitoris peitos peito tetas mamilo cu bunda bundao anus gozar gozada gozo porra semen esperma masturbar
masturbacao punheta punhetar boquete boquetes chupar chupada sexo sexual porno pornografia pornografico
pelado pelada nudez tesao tesudo tesuda excitado excitada vadia vagabunda orgia suruba estupro estuprar
estuprador pedofilia pedofilo onlyfans
""","E","pt")
block("""sexy sensual erotico erotica quente lujurioso luxuria beijo beijar beijando pegar pegacao
despir voluptuosa gostosa gostoso
""","S","pt")
for t in ["quero te foder","te quero foder","chupa meu pau","manda nudes","foto pelada","fotos peladas",
 "sexo anal","sexo oral","sexo vaginal","video porno","atriz porno"]:
    add(t,"E","pt")
# ================= FRENCH =================
block("""baiser baise baisant niquer nique putain bite penis queue chibre zob chatte vagin vulve clitoris
seins nichons mamelon cul anus fesses foutre sperme masturber masturbation branler branlette sucer pipe
fellation sexe sexuel porno pornographie pornographique nu nue nus nues nudite chaud chaude excite excitee
salope orgie partouze viol violer violeur pedophilie pedophile onlyfans
""","E","fr")
block("""sexy sensuel erotique erotica luxurieux luxure baiser embrasser bisou draguer deshabiller voluptueuse
""","S","fr")
for t in ["je veux te baiser","suce moi","envoie des nudes","photo nue","photos nues","sexe anal",
 "sexe oral","sexe vaginal","video porno","actrice porno"]:
    add(t,"E","fr")
# ================= GERMAN =================
block("""ficken fickt gefickt hure nutte schlampe schwanz penis pimmel glied muschi vagina scheide vulva
klitoris titten bruste brust arsch anus po hintern sperma ejakulation ejakulieren masturbieren masturbation
wichsen wichser blasen blowjob lutschen sex sexuell analsex vaginalsex oralsex porno pornografie pornografisch
 nackt nacktheit geil erregt fotze orgie gangbang vergewaltigung vergewaltigen vergewaltiger padophilie onlyfans
""","E","de")
block("""sexy sinnlich erotisch erotik lustvoll lust kuss kussen knutschen anmachen ausziehen entkleiden kurvig
""","S","de")
for t in ["ich will dich ficken","blas mir","schick nudes","nacktbild","nacktbilder","analverkehr","oralverkehr","pornovideo"]:
    add(t,"E","de")
# ================= ITALIAN =================
block("""scopare scopata scopo puttana troia cazzo pene minchia uccello figa fica vagina vulva clitoride
tette seno capezzolo culo ano chiappe sborra sperma eiaculazione masturbarsi masturbazione sega seghe
pompino pompini succhiare sesso sessuale porno pornografia pornografico nudo nuda nudita eccitato eccitata
arrapato arrapata orgia gangbang stupro stuprare stupratore pedofilia pedofilo onlyfans
""","E","it")
block("""sexy sensuale erotico erotica lussurioso lussuria bacio baciare limonare rimorchiare spogliarsi formosa
""","S","it")
for t in ["voglio scoparti","succhiamelo","manda nudes","foto nuda","foto nude","sesso anale","sesso orale","sesso vaginale","video porno"]:
    add(t,"E","it")
print("stage1 rows:", len(rows))
json.dump({t:list(v) for t,v in rows.items()}, open("/tmp/rows1.json","w"))
