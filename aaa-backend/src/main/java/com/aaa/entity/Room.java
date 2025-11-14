package com.aaa.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "room")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String roomUuid = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "script_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user", "genre"})
    private Script script;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "host_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User host;

    @Column(nullable = false)
    private String status = "waiting";  
    // waiting / active / closed

    @Column(nullable = false)
    private int participantCount = 0;   // ⭐ 1:1 방 인원 체크용

    public Room() { }

    public Long getId() { return id; }
    public String getRoomUuid() { return roomUuid; }

    public Script getScript() { return script; }
    public void setScript(Script script) { this.script = script; }

    public User getHost() { return host; }
    public void setHost(User host) { this.host = host; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }
}
