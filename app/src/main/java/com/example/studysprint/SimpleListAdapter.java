package com.example.studysprint;
import android.view.LayoutInflater; import android.view.View; import android.view.ViewGroup; import android.widget.TextView;
import androidx.annotation.NonNull; import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList; import java.util.List;
/** Generic cute card list used across 4.0 hub screens. */
public class SimpleListAdapter extends RecyclerView.Adapter<SimpleListAdapter.VH> {
    public static class Item {
        public final String emoji,title,desc,badge; public final Object payload;
        public Item(String e,String t,String d,String b,Object p){emoji=e;title=t;desc=d;badge=b;payload=p;}
        public Item(String e,String t,String d){this(e,t,d,"",null);}
    }
    public interface Listener { void onClick(Item item); }
    private final List<Item> items=new ArrayList<>(); private final Listener listener;
    public SimpleListAdapter(Listener l){listener=l;}
    public void setItems(List<Item> list){items.clear(); if(list!=null)items.addAll(list); notifyDataSetChanged();}
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p,int v){
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_simple,p,false));}
    @Override public void onBindViewHolder(@NonNull VH h,int pos){
        Item i=items.get(pos);
        h.emoji.setText(i.emoji); h.emoji.setVisibility(i.emoji==null||i.emoji.isEmpty()?View.GONE:View.VISIBLE);
        h.title.setText(i.title); h.desc.setText(i.desc);
        h.desc.setVisibility(i.desc==null||i.desc.isEmpty()?View.GONE:View.VISIBLE);
        h.badge.setText(i.badge); h.badge.setVisibility(i.badge==null||i.badge.isEmpty()?View.GONE:View.VISIBLE);
        h.itemView.setOnClickListener(v->{ if(listener!=null) listener.onClick(i); });
    }
    @Override public int getItemCount(){return items.size();}
    static class VH extends RecyclerView.ViewHolder{
        TextView emoji,title,desc,badge;
        VH(View v){super(v);emoji=v.findViewById(R.id.tvSimpleEmoji);title=v.findViewById(R.id.tvSimpleTitle);
            desc=v.findViewById(R.id.tvSimpleDesc);badge=v.findViewById(R.id.tvSimpleBadge);}
    }
}
