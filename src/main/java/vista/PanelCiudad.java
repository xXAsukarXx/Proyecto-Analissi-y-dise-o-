package vista;

import estructuras.Arco;
import estructuras.Vertice;
import hilos.ControladorSimulacion;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import modelo.Emergencia;
import modelo.Sede;
import modelo.TipoServicio;

public class PanelCiudad extends JPanel {
    private final ControladorSimulacion controlador;

    public PanelCiudad(ControladorSimulacion controlador) {
        this.controlador = controlador;
        setPreferredSize(new Dimension(700, 560));
        setBackground(new Color(38, 56, 44));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarManzanasYEdificios(g2);
        dibujarCallesYConexiones(g2);
        dibujarIntersecciones(g2);
        dibujarSedes(g2);
        dibujarEmergenciasYVehiculos(g2);
        dibujarLeyenda(g2);
    }

    private void dibujarManzanasYEdificios(Graphics2D g2) {
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                int bx = 112 + (col * 170);
                int by = 102 + (fila * 130);

                g2.setColor(new Color(66, 73, 73));
                g2.fillRoundRect(bx, by, 126, 86, 12, 12);

                g2.setColor(new Color(46, 68, 53));
                g2.fillRoundRect(bx + 5, by + 5, 116, 76, 8, 8);

                if (fila == 1 && col == 1) {
                    g2.setColor(new Color(52, 152, 219, 140));
                    g2.fillOval(bx + 48, by + 28, 30, 30);
                    g2.setColor(new Color(39, 174, 96));
                    g2.fillOval(bx + 15, by + 15, 18, 18);
                    g2.fillOval(bx + 92, by + 52, 18, 18);
                    g2.fillOval(bx + 90, by + 14, 16, 16);
                } else {
                    dibujarEdificioCivil(g2, bx + 12, by + 12, 46, 62, new Color(86, 101, 115));
                    dibujarEdificioCivil(g2, bx + 68, by + 12, 46, 28, new Color(113, 125, 126));
                    dibujarEdificioCivil(g2, bx + 68, by + 46, 46, 28, new Color(93, 109, 126));
                }
            }
        }
    }

    private void dibujarEdificioCivil(Graphics2D g2, int x, int y, int w, int h, Color colorTecho) {
        g2.setColor(new Color(20, 25, 28, 130));
        g2.fillRoundRect(x + 3, y + 3, w, h, 6, 6);

        g2.setColor(colorTecho);
        g2.fillRoundRect(x, y, w, h, 6, 6);

        g2.setColor(colorTecho.darker());
        g2.drawRoundRect(x + 4, y + 4, w - 8, h - 8, 4, 4);
    }

    private void dibujarCallesYConexiones(Graphics2D g2) {
        Vertice origen = controlador.grafo.inicio;
        while (origen != null) {
            Arco arco = origen.sigA;
            while (arco != null) {
                Vertice destino = arco.destino;
                boolean esDobleVia = existeArcoInverso(destino, origen);

                g2.setStroke(new BasicStroke(esDobleVia ? 11f : 8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(33, 37, 41));
                g2.drawLine(origen.x, origen.y, destino.x, destino.y);

                g2.setStroke(new BasicStroke(esDobleVia ? 8f : 5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(esDobleVia ? new Color(73, 80, 87) : new Color(95, 103, 112));
                g2.drawLine(origen.x, origen.y, destino.x, destino.y);

                if (esDobleVia) {
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.setColor(new Color(241, 196, 15, 190));
                    g2.drawLine(origen.x, origen.y, destino.x, destino.y);
                }

                dibujarFlechaDireccion(g2, origen.x, origen.y, destino.x, destino.y, !esDobleVia);
                dibujarPesoArista(g2, origen, destino, arco.peso, esDobleVia);

                arco = arco.sigA;
            }
            origen = origen.sigV;
        }
    }

    private boolean existeArcoInverso(Vertice desde, Vertice hacia) {
        Arco aux = desde.sigA;
        while (aux != null) {
            if (aux.destino == hacia) return true;
            aux = aux.sigA;
        }
        return false;
    }

    private void dibujarFlechaDireccion(Graphics2D g2, int x1, int y1, int x2, int y2, boolean unaVia) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double angulo = Math.atan2(dy, dx);
        double distancia = Math.hypot(dx, dy);
        if (distancia < 30) return;

        double factor = unaVia ? 0.65 : 0.73;
        int fx = (int) (x1 + dx * factor);
        int fy = (int) (y1 + dy * factor);

        AffineTransform original = g2.getTransform();
        g2.translate(fx, fy);
        g2.rotate(angulo);

        g2.setColor(unaVia ? new Color(0, 230, 255) : new Color(230, 230, 230));
        int tam = unaVia ? 7 : 5;
        int[] px = {tam, -tam, -tam};
        int[] py = {0, -tam + 1, tam - 1};
        g2.fillPolygon(px, py, 3);

        g2.setTransform(original);
    }

    private void dibujarPesoArista(Graphics2D g2, Vertice o, Vertice d, int peso, boolean dobleVia) {
        int mx = (o.x + d.x) / 2;
        int my = (o.y + d.y) / 2;

        if (o.x != d.x && o.y != d.y) {
            mx -= 10;
            my -= 8;
        } else if (dobleVia) {
            my -= 10;
        } else {
            my -= 9;
        }

        g2.setColor(new Color(18, 22, 26, 225));
        g2.fillRoundRect(mx - 10, my - 10, 22, 14, 6, 6);
        g2.setColor(new Color(174, 214, 241));
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString(String.valueOf(peso), mx - 6, my + 1);
    }

    private void dibujarIntersecciones(Graphics2D g2) {
        Vertice temp = controlador.grafo.inicio;
        while (temp != null) {
            g2.setColor(new Color(33, 47, 61));
            g2.fillOval(temp.x - 13, temp.y - 13, 26, 26);
            g2.setColor(new Color(213, 216, 220));
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(temp.x - 13, temp.y - 13, 26, 26);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString(temp.nombre, temp.x - 8, temp.y + 4);

            temp = temp.sigV;
        }
    }

    private void dibujarSedes(Graphics2D g2) {
        Sede s = controlador.inicioSedes;
        while (s != null) {
            int sx = s.ubicacion.x;
            int sy = s.ubicacion.y - 28;

            g2.setColor(new Color(10, 15, 20, 160));
            g2.fillRoundRect(sx - 15, sy - 10, 34, 24, 6, 6);

            if (s.tipo == TipoServicio.HOSPITAL) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.setColor(new Color(231, 76, 60));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.fillRect(sx - 2, sy - 7, 4, 14);
                g2.fillRect(sx - 7, sy - 2, 14, 4);
            } else if (s.tipo == TipoServicio.BOMBEROS) {
                g2.setColor(new Color(211, 47, 47));
                g2.fillRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.setColor(new Color(241, 196, 15));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString("B", sx - 4, sy + 4);
            } else {
                g2.setColor(new Color(27, 79, 114));
                g2.fillRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.setColor(new Color(93, 173, 226));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(sx - 17, sy - 12, 34, 24, 6, 6);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.drawString("P", sx - 4, sy + 4);
            }

            g2.setColor(new Color(15, 20, 25, 220));
            g2.fillRoundRect(sx - 32, sy - 27, 64, 13, 5, 5);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.drawString(s.nombre, sx - 27, sy - 17);

            s = s.sigSede;
        }
    }

    private void dibujarEmergenciasYVehiculos(Graphics2D g2) {
        boolean parpadeo = (System.currentTimeMillis() / 180) % 2 == 0;

        Emergencia em = controlador.inicioEmergencias;
        while (em != null) {
            if (!"Finalizada".equals(em.estado)) {
                int ex = em.ubicacion.x;
                int ey = em.ubicacion.y;

                int radio = parpadeo ? 22 : 18;
                g2.setColor(new Color(255, 82, 82, 110));
                g2.fillOval(ex - radio, ey - radio, radio * 2, radio * 2);
                g2.setColor(new Color(255, 213, 79));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(ex - radio, ey - radio, radio * 2, radio * 2);

                String textoEm = "!" + em.id + " " + em.tipo.nombreEmergencia;
                g2.setColor(new Color(183, 28, 28));
                g2.fillRoundRect(ex - 35, ey + 15, 70, 15, 6, 6);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                g2.drawString(textoEm, ex - 31, ey + 26);
            }

            if (em.vehiculoVisible) {
                int vx = (int) Math.round(em.vehiculoX);
                int vy = (int) Math.round(em.vehiculoY);

                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRoundRect(vx - 14, vy - 8, 32, 20, 7, 7);

                if (em.tipo == TipoServicio.HOSPITAL) {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(vx - 16, vy - 10, 32, 20, 7, 7);
                    g2.setColor(Color.RED);
                    g2.fillRect(vx - 14, vy - 2, 28, 4);
                    g2.setColor(parpadeo ? Color.RED : Color.ORANGE);
                    g2.fillOval(vx - 3, vy - 7, 6, 6);
                } else if (em.tipo == TipoServicio.BOMBEROS) {
                    g2.setColor(new Color(211, 47, 47));
                    g2.fillRoundRect(vx - 17, vy - 10, 34, 20, 6, 6);
                    g2.setColor(Color.LIGHT_GRAY);
                    g2.fillRect(vx - 12, vy - 3, 22, 6);
                    g2.setColor(parpadeo ? Color.YELLOW : Color.RED);
                    g2.fillOval(vx + 8, vy - 6, 6, 6);
                } else {
                    g2.setColor(new Color(21, 67, 96));
                    g2.fillRoundRect(vx - 16, vy - 10, 32, 20, 7, 7);
                    g2.setColor(Color.WHITE);
                    g2.fillRect(vx - 6, vy - 9, 12, 18);
                    g2.setColor(parpadeo ? Color.BLUE : Color.RED);
                    g2.fillRect(vx - 2, vy - 6, 4, 12);
                }

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(vx - 16, vy - 10, 32, 20, 7, 7);

                g2.setColor(Color.YELLOW);
                g2.fillOval(vx + 9, vy - 14, 14, 12);
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("SansSerif", Font.BOLD, 8));
                g2.drawString(String.valueOf(em.id), vx + 11, vy - 5);
            }

            em = em.sigEmergencia;
        }
    }

    private void dibujarLeyenda(Graphics2D g2) {
        int y = getHeight() - 32;
        g2.setColor(new Color(18, 24, 30, 230));
        g2.fillRoundRect(15, y - 5, getWidth() - 30, 28, 8, 8);

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(new Color(231, 76, 60));
        g2.drawString("[+] Hospital", 28, y + 13);

        g2.setColor(new Color(230, 126, 34));
        g2.drawString("[B] Bomberos", 125, y + 13);

        g2.setColor(new Color(93, 173, 226));
        g2.drawString("[P] Policía", 230, y + 13);

        g2.setColor(new Color(0, 230, 255));
        g2.drawString("--> Calle 1 vía", 320, y + 13);

        g2.setColor(new Color(241, 196, 15));
        g2.drawString("== Doble vía", 430, y + 13);

        g2.setColor(new Color(255, 213, 79));
        g2.drawString("(!) Emergencia", 540, y + 13);
    }
}