package com.campusconnect.portaldocente.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acta de cursada/evaluaciones por curso y periodo.
 */
@Entity
@Table(
        name = "acta",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_acta_curso_periodo",
                columnNames = {"curso_id", "periodo"}
        )
)
public class Acta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    @Column(name = "periodo", nullable = false, length = 50)
    private String periodo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoActa estado;

    @Column(name = "window_open_at", nullable = false)
    private LocalDateTime windowOpenAt;

    @Column(name = "window_close_at", nullable = false)
    private LocalDateTime windowCloseAt;

    @Column(name = "cerrada_en")
    private LocalDateTime cerradaEn;

    @Column(name = "cerrada_por")
    private Long cerradaPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", insertable = false, updatable = false)
    private Curso curso;

    /** Items del acta: cascade + orphanRemoval para altas/bajas/actualizaciones. */
    @OneToMany(
            mappedBy = "acta",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ActaItem> items = new ArrayList<>();

    // ===== Helpers bidireccionales =====

    public void addItem(ActaItem item) {
        items.add(item);
        item.setActa(this);
    }

    public void removeItem(ActaItem item) {
        items.remove(item);
        item.setActa(null);
    }

    /** Limpia la colección manteniendo la relación en ambos lados. */
    public void clearItems() {
        for (ActaItem i : new ArrayList<>(items)) {
            removeItem(i);
        }
    }

    // ===== Getters/Setters =====

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCursoId() { return cursoId; }
    public void setCursoId(Long cursoId) { this.cursoId = cursoId; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public EstadoActa getEstado() { return estado; }
    public void setEstado(EstadoActa estado) { this.estado = estado; }

    public LocalDateTime getWindowOpenAt() { return windowOpenAt; }
    public void setWindowOpenAt(LocalDateTime windowOpenAt) { this.windowOpenAt = windowOpenAt; }

    public LocalDateTime getWindowCloseAt() { return windowCloseAt; }
    public void setWindowCloseAt(LocalDateTime windowCloseAt) { this.windowCloseAt = windowCloseAt; }

    public LocalDateTime getCerradaEn() { return cerradaEn; }
    public void setCerradaEn(LocalDateTime cerradaEn) { this.cerradaEn = cerradaEn; }

    public Long getCerradaPor() { return cerradaPor; }
    public void setCerradaPor(Long cerradaPor) { this.cerradaPor = cerradaPor; }

    public Curso getCurso() { return curso; }

    public List<ActaItem> getItems() { return items; }
    public void setItems(List<ActaItem> items) { this.items = items; }
}
