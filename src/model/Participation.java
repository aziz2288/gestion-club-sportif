package model;

import java.time.LocalDateTime;

public class Participation {
    private int  id;
    private int  membreId;
    private int  seanceId;
    private LocalDateTime  dateInscription; // date/heure de la demande
    
    public Participation() {
        this.dateInscription = LocalDateTime.now();
    }

    public Participation(int membreId, int seanceId) {
        this();
        setMembreId(membreId);
        setSeanceId(seanceId);
    }
    
    public int           getId()              { return id; }
    public void          setId(int id)         { this.id = id; }

    public int           getMembreId()         { return membreId; }
    public void          setMembreId(int v) {
        if (v <= 0)
            throw new IllegalArgumentException("membreId invalide.");
        this.membreId = v;
    }

    public int           getSeanceId()         { return seanceId; }
    public void          setSeanceId(int v) {
        if (v <= 0)
            throw new IllegalArgumentException("seanceId invalide.");
        this.seanceId = v;
    }

    public LocalDateTime  getDateInscription()  { return dateInscription; }
    public void           setDateInscription(LocalDateTime d) {
        this.dateInscription = d;
    }

    @Override
    public String toString() {
        return "Participation{id=" + id
            + ", membreId="  + membreId
            + ", seanceId="  + seanceId
            + ", date="      + dateInscription + '}';
    }
}
