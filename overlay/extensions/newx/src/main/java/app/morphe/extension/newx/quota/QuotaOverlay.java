package app.morphe.extension.newx.quota;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;
/** Best-effort end-card overlay attached to the current activity's content view. */
public final class QuotaOverlay {
    private static volatile Activity current;
    private static volatile boolean registered=false;
    private QuotaOverlay(){}
    private static void track(){
        if(registered) return;
        synchronized(QuotaOverlay.class){ if(registered) return;
            Context c=Utils.getContext();
            if(c instanceof Application){
                ((Application)c).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
                    public void onActivityResumed(Activity a){current=a;}
                    public void onActivityPaused(Activity a){ if(current==a) current=null; }
                    public void onActivityCreated(Activity a,Bundle b){}
                    public void onActivityStarted(Activity a){}
                    public void onActivityStopped(Activity a){}
                    public void onActivitySaveInstanceState(Activity a,Bundle b){}
                    public void onActivityDestroyed(Activity a){}
                });
                registered=true;
            }
        }
    }
    public static void show(QuotaCore.Surface surface, boolean animate, boolean suggestions){
        try{
            track();
            Activity a=current; if(a==null) return;
            Context ctx=a;
            ViewGroup root=(ViewGroup)a.getWindow().getDecorView().findViewById(android.R.id.content);
            View existing=root.findViewWithTag("qpf_endcard");
            if(existing!=null) root.removeView(existing);
            TextView tv=new TextView(ctx);
            tv.setTag("qpf_endcard");
            tv.setText("You\u2019ve reached the end");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(24,24,24,24);
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,Gravity.BOTTOM);
            root.addView(tv,lp);
            if(animate && surface==QuotaCore.Surface.HOME){ tv.setAlpha(0f); tv.animate().alpha(1f).setDuration(600).start(); }
        }catch(Throwable ignored){}
    }
}
