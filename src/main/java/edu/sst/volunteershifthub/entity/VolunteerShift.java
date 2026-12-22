package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shift_title", nullable = false, length = 150)
    private String shiftTitle;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "volunteer_shift_cause_tags",
            joinColumns = @JoinColumn(name = "volunteer_shift_id")
    )
    @OrderColumn(name = "tag_order")
    @Column(name = "tag", nullable = false, length = 100)
    private List<String> causeTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;

    protected VolunteerShift() {
    }

    public VolunteerShift(String shiftTitle, String description, List<String> causeTags, OrganizerProfile owner) {
        this.shiftTitle = shiftTitle;
        this.description = description;
        this.causeTags = new ArrayList<>(causeTags);
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getShiftTitle() {
        return shiftTitle;
    }

    public void setShiftTitle(String shiftTitle) {
        this.shiftTitle = shiftTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = new ArrayList<>(causeTags);
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public void setOwner(OrganizerProfile owner) {
        this.owner = owner;
    }
}
