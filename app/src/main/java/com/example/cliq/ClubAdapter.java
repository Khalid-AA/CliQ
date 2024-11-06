package com.example.cliq;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ClubAdapter extends RecyclerView.Adapter<ClubAdapter.MyViewHolder> {

    Context context;
    ArrayList<Club> clubList;
    OnItemClickListener onItemClickListener;
    private boolean showMembersCount;  // Flag to toggle between showing members count or email

    // Constructor now accepts showMembersCount flag
    public ClubAdapter(Context context, ArrayList<Club> clubList, boolean showMembersCount) {
        this.context = context;
        this.clubList = clubList;
        this.showMembersCount = showMembersCount;  // Initialize the flag
    }

    @NonNull
    @Override
    public ClubAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for the list items (recycler_view_row_club)
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.recycler_view_row, parent, false);
        return new ClubAdapter.MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClubAdapter.MyViewHolder holder, int position) {
        // Bind the data from the clubList to the views in the row
        Club club = clubList.get(position);

        holder.clubName.setText(club.getClub_name());

        // Toggle visibility based on the flag
        if (showMembersCount) {
            holder.clubEmail.setVisibility(View.GONE);  // Hide email
            holder.clubMemberCount.setVisibility(View.VISIBLE);  // Show member count
            getMembersCount(club.getClub_name(), holder.clubMemberCount);
        } else {
            holder.clubMemberCount.setVisibility(View.GONE);  // Hide member count
            holder.clubEmail.setVisibility(View.VISIBLE);  // Show email
            holder.clubEmail.setText(club.getClub_email());
        }

        // Set a click listener for each item
        holder.itemView.setOnClickListener(view -> onItemClickListener.onClick(club));
    }

    @Override
    public int getItemCount() {
        return clubList.size();
    }

    // Method to get the members count for a specific club from Firebase
    private void getMembersCount(String clubName, TextView clubMemberCount) {
        // Reference to the specific club's "members" node in Firebase
        DatabaseReference clubRef = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName).child("members");

        // Get the count of children (members) in the "members" node
        clubRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // The number of members is the number of children under the "members" node
                int memberCount = (int) dataSnapshot.getChildrenCount();
                clubMemberCount.setText("Members: " + memberCount);  // Update the TextView with the member count
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(context, "Failed to retrieve member count", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        // Views from the row layout for club name, email, and member count
        TextView clubName, clubEmail, clubMemberCount;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            clubName = itemView.findViewById(R.id.list_club_name);
            clubEmail = itemView.findViewById(R.id.list_club_email);
            clubMemberCount = itemView.findViewById(R.id.list_club_member_count);  // Reference to the new members count TextView
        }
    }

    // Setter for the item click listener
    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    // Interface to handle click events
    public interface OnItemClickListener {
        void onClick(Club club);
    }
}
