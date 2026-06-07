package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification {
    private int              id;
    private int              membreId;
    private TypeNotification type;
    private String           message;
    private LocalDateTime    dateCreation;
    private boolean          lu;
    private Integer          lienId;
    
    public Notification() {
        this.dateCreation = LocalDateTime.now();
        this.lu           = false;
    }

    /** Constructeur principal — utilisé par NotificationController. */
    public Notification(int membreId, TypeNotification type,
                        String message, Integer lienId) {
        this();
        this.membreId = membreId;
        this.type     = type;
        this.message  = message;
        this.lienId   = lienId;
    }
    
    public int             getId()            { return id; }
    public void            setId(int id)       { this.id = id; }

    public int             getMembreId()      { return membreId; }
    public void            setMembreId(int v) { this.membreId = v; }

    public TypeNotification getType()          { return type; }
    public void             setType(TypeNotification t) { this.type = t; }

    public String           getMessage()       { return message; }
    public void             setMessage(String m) { this.message = m; }

    public LocalDateTime    getDateCreation()  { return dateCreation; }
    public void             setDateCreation(LocalDateTime d) {
        this.dateCreation = d;
    }

    public boolean          isLu()             { return lu; }
    public void             setLu(boolean lu)  { this.lu = lu; }

    public Integer           getLienId()        { return lienId; }
    public void              setLienId(Integer l) { this.lienId = l; }
    
    public String getDateFormatee() {
        if (dateCreation == null) return "—";
        LocalDateTime mtn = LocalDateTime.now();
        if (dateCreation.toLocalDate().equals(mtn.toLocalDate()))
            return "Aujourd'hui "
                + dateCreation.format(DateTimeFormatter.ofPattern("HH:mm"));
        if (dateCreation.toLocalDate()
                .equals(mtn.toLocalDate().minusDays(1)))
            return "Hier "
                + dateCreation.format(DateTimeFormatter.ofPattern("HH:mm"));
        return dateCreation.format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    /**
     * Texte affiché dans la liste : icône + message.
     */
    public String getTexteComplet() {
        return (type != null ? type.getIcone() + " " : "") + message;
    }

    @Override
    public String toString() {
        return "Notification{id=" + id
            + ", type="    + type
            + ", lu="     + lu
            + ", date="   + dateCreation + '}';
    }
}
