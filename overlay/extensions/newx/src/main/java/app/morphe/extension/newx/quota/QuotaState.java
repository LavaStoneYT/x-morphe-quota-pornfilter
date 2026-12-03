package app.morphe.extension.newx.quota;
public final class QuotaState {
    public String date; public int count; public String animDate;
    public java.util.LinkedHashSet<String> seen = new java.util.LinkedHashSet<>();
    public QuotaState(String date,int count,String animDate){this.date=date;this.count=count;this.animDate=animDate;}
}
