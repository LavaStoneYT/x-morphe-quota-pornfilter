#!/usr/bin/env python3
import sys
path=sys.argv[1]
src=open(path).read()
if "QPF_DISPATCH" in src:
    print("already patched"); sys.exit(0)
stubs="\n    // QPF_DISPATCH bridges (installed by Porn-trigger filter patch; null until then)\n    public static String getQuotedPostText(Object post) { return null; }\n    public static String getParentPostText(Object post) { return null; }\n    public static String getPostMediaJson(Object post) { return null; }\n"
idx=src.rstrip().rfind("}")
src=src[:idx]+stubs+"\n"+src[idx:]
anchor="public static Object filterTimelineItems(Object timelineItems) {"
a=src.find(anchor)
assert a>=0, "public entry not found"
ret=src.find("return filterTimelineItems(", a)
assert ret>=0
src=src[:ret]+"Object __qpf = filterTimelineItems("+src[ret+len("return filterTimelineItems("):]
memo=src.find("RESULT_MEMO", ret)
close=src.find(");", memo)
assert close>=0
dispatch="\n        // QPF_DISPATCH\n        __qpf = app.morphe.extension.newx.timeline.PornFilter.apply(__qpf, PRODUCTION_MODEL_ACCESS);\n        __qpf = app.morphe.extension.newx.timeline.QuotaGate.apply(__qpf, PRODUCTION_MODEL_ACCESS);\n        return __qpf;"
src=src[:close+2]+dispatch+src[close+2:]
open(path,"w").write(src)
print("dispatch applied")
