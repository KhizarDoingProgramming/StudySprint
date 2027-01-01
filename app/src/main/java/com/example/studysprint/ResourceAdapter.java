package com.example.studysprint;
import android.view.LayoutInflater; import android.view.View; import android.view.ViewGroup; import android.widget.TextView;
import androidx.annotation.NonNull; import androidx.recyclerview.widget.RecyclerView;
import com.example.studysprint.data.model.LearningResource;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList; import java.util.List;
public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.VH> {
    public interface Listener {
        void onOpen(LearningResource r);
        void onBookmark(LearningResource r);
        void onExtra(LearningResource r);
    }
    private final List<LearningResource> items=new ArrayList<>();
    private final Listener listener; private final String extraLabel;
    public ResourceAdapter(Listener l,String extraLabel){listener=l;this.extraLabel=extraLabel;}
    public void setItems(List<LearningResource> list){items.clear(); if(list!=null)items.addAll(list); notifyDataSetChanged();}
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p,int v){
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_learning_resource,p,false));}
    @Override public void onBindViewHolder(@NonNull VH h,int pos){
        LearningResource r=items.get(pos);
        h.type.setText(r.type); h.cost.setText(r.costStatus); h.title.setText(r.title);
        StringBuilder meta=new StringBuilder(r.provider);
        if(!r.subject.isEmpty()) meta.append(" · ").append(r.subject);
        if(!r.difficulty.isEmpty()) meta.append(" · ").append(r.difficulty);
        if(!r.language.isEmpty()) meta.append(" · ").append(r.language);
        meta.append("\nVerified ").append(r.verifiedAt);
        if(r.progressStatus!=null && !r.progressStatus.isEmpty()) meta.append(" · ").append(r.progressStatus);
        h.meta.setText(meta.toString());
        h.desc.setText(r.description);
        h.desc.setVisibility(r.description.isEmpty()?View.GONE:View.VISIBLE);
        h.bookmark.setText(r.bookmarked?R.string.btn_bookmarked:R.string.btn_bookmark);
        h.itemView.setOnClickListener(v->listener.onOpen(r));
        h.open.setOnClickListener(v->listener.onOpen(r));
        h.bookmark.setOnClickListener(v->listener.onBookmark(r));
        if(extraLabel!=null){ h.extra.setVisibility(View.VISIBLE); h.extra.setText(extraLabel);
            h.extra.setOnClickListener(v->listener.onExtra(r)); }
        else h.extra.setVisibility(View.GONE);
    }
    @Override public int getItemCount(){return items.size();}
    static class VH extends RecyclerView.ViewHolder{
        TextView type,cost,title,meta,desc; MaterialButton open,bookmark,extra;
        VH(View v){super(v);type=v.findViewById(R.id.tvResType);cost=v.findViewById(R.id.tvResCost);
            title=v.findViewById(R.id.tvResTitle);meta=v.findViewById(R.id.tvResMeta);desc=v.findViewById(R.id.tvResDesc);
            open=v.findViewById(R.id.btnResOpen);bookmark=v.findViewById(R.id.btnResBookmark);extra=v.findViewById(R.id.btnResExtra);}
    }
}
