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

    @Column
    private String status = "waiting"; // waiting / active / closed

    @Column(name = "current_count")
    private Integer currentCount = 0;

    @Column(name = "participant_count")
    private Integer participantCount = 0;

    // 기본 생성자
    public Room() {}

    // Getter / Setter
    public Long getId() { return id; }
    public String getRoomUuid() { return roomUuid; }
    public Script getScript() { return script; }
    public void setScript(Script script) { this.script = script; }
    public User getHost() { return host; }
    public void setHost(User host) { this.host = host; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }
    public Integer getParticipantCount() { return participantCount; }
    public void setParticipantCount(Integer participantCount) { this.participantCount = participantCount; }
}
