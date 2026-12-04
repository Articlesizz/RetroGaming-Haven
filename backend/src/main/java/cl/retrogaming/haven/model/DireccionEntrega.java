package cl.retrogaming.haven.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Dirección guardada dentro de la orden (copia del momento de la compra). */
@Embeddable
public class DireccionEntrega {
    @Column(length = 150) private String calle;
    @Column(length = 80) private String departamento;
    @Column(length = 80) private String region;
    @Column(length = 80) private String comuna;
    @Column(length = 500) private String notas;

    protected DireccionEntrega() { }
    public DireccionEntrega(String calle, String departamento, String region, String comuna, String notas) {
        this.calle = calle; this.departamento = departamento; this.region = region; this.comuna = comuna; this.notas = notas;
    }
    public String getCalle() { return calle; }
    public String getDepartamento() { return departamento; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getNotas() { return notas; }
}
