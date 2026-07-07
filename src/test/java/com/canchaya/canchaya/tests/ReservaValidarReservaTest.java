package com.canchaya.canchaya.tests;

import static org.openxava.jpa.XPersistence.getManager;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalTime;

import org.openxava.tests.ModuleTestBase;

import com.canchaya.canchaya.model.Cancha;
import com.canchaya.canchaya.model.Horario;
import com.canchaya.canchaya.model.Reserva;
import com.canchaya.canchaya.model.TipoDeporte;

/**
 * Pruebas de caja blanca para validar la cobertura de sentencias y
 * decisiones del método validarReserva(), utilizando los datos de
 * prueba del proyecto.
 */
public class ReservaValidarReservaTest extends ModuleTestBase {

    public ReservaValidarReservaTest(String testName) {
        super(testName, "Reserva");
    }

   
    private TipoDeporte crearTipoDeporte(String nombreExacto) throws Exception {
        TipoDeporte t = new TipoDeporte();
        t.setNombre(nombreExacto); // debe coincidir EXACTO con "Fútbol"/"Básquet" (equalsIgnoreCase)
        getManager().persist(t);
        getManager().flush();
        return t;
    }

    private Cancha crearCancha(String nombre, TipoDeporte tipo) throws Exception {
        Cancha c = new Cancha();
        c.setNombre(nombre);
        c.setTipoDeporte(tipo);
        c.setUbicacion("Quito");
        c.setCapacidad(10);
        getManager().persist(c);
        getManager().flush();
        return c;
    }

    private Horario crearHorario(Cancha cancha, LocalDate fecha, LocalTime inicio, LocalTime fin) throws Exception {
        Horario h = new Horario();
        h.setCancha(cancha);
        h.setFecha(fecha);
        h.setHoraInicio(inicio);
        h.setHoraFin(fin);
        getManager().persist(h);
        getManager().flush();
        return h;
    }

    /** Invoca el método privado validarReserva() y desenvuelve la excepción real (si la hay). */
    private void invocarValidarReserva(Reserva r) throws Throwable {
        Method m = Reserva.class.getDeclaredMethod("validarReserva");
        m.setAccessible(true);
        try {
            m.invoke(r);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    // ---------------------------------------------------------------
    // CB-01: horario == null -> N2 = V -> return (no valida)
    // ---------------------------------------------------------------
    public void testCB01_horarioNulo_noValida() throws Throwable {
        login("admin", "admin");

        Reserva r = new Reserva();
        r.setCancha(null);
        r.setHorario(null);

        invocarValidarReserva(r); // no debe lanzar excepción
        // Si se llega hasta aquí sin excepción, el caso pasó.
    }

    // ---------------------------------------------------------------
    // CB-02: horario.cancha.id != cancha.id -> N2=F, N4=V -> throw
    // ---------------------------------------------------------------
    public void testCB02_horarioNoPerteneceACancha() throws Throwable {
        login("admin", "admin");

        Cancha canchaA = new Cancha();
        canchaA.setId(1L);

        Cancha canchaB = new Cancha();
        canchaB.setId(2L); // distinta de canchaA a propósito

        Horario horarioDeB = new Horario();
        horarioDeB.setCancha(canchaB);

        Reserva r = new Reserva();
        r.setCancha(canchaA);      // la reserva apunta a la cancha A...
        r.setHorario(horarioDeB);  // ...pero el horario pertenece a la cancha B

        try {
            invocarValidarReserva(r);
            fail("Se esperaba IllegalArgumentException por horario que no pertenece a la cancha");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("no pertenece a la cancha"));
        }
    }

    // ---------------------------------------------------------------
    // CB-03: cancha ya ocupada -> N4=F, N7=V -> throw
    // Reutiliza datos semilla: Horario #1 ya tiene la Reserva #1 Activa.
    // ---------------------------------------------------------------
    public void testCB03_canchaYaOcupada() throws Throwable {
        login("admin", "admin");

        Cancha cancha1 = getManager().find(Cancha.class, 1L);
        Horario horario1 = getManager().find(Horario.class, 1L); // ocupado (dato semilla)

        Reserva r = new Reserva();
        r.setCancha(cancha1);
        r.setHorario(horario1);

        try {
            invocarValidarReserva(r);
            fail("Se esperaba IllegalArgumentException por cancha ya ocupada");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("ya está ocupada"));
        }
    }

    // ---------------------------------------------------------------
    // CB-04: datos incompletos (tipoDeporte == null) -> N9=F -> omite duración
    // ---------------------------------------------------------------
    public void testCB04_datosIncompletos_omiteValidacionDuracion() throws Throwable {
        login("admin", "admin");

        TipoDeporte futbol = crearTipoDeporte("Fútbol");
        Cancha canchaPersistida = crearCancha("Cancha CB04", futbol);
        // Duración deliberadamente larga: NO debe evaluarse porque la guarda N9 falla.
        Horario horario = crearHorario(canchaPersistida, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(23, 0));

        // Objeto "sombra" con el mismo id (pasa la validación de correspondencia N4)
        // pero sin tipoDeporte, para forzar N9 = F.
        Cancha canchaSinTipoDeporte = new Cancha();
        canchaSinTipoDeporte.setId(canchaPersistida.getId());

        Reserva r = new Reserva();
        r.setCancha(canchaSinTipoDeporte);
        r.setHorario(horario);

        invocarValidarReserva(r); // no debe lanzar excepción: se omite la validación de duración
    }

    // ---------------------------------------------------------------
    // CB-05 / CB-06: Fútbol, sobre y dentro del límite de 120 min
    // ---------------------------------------------------------------
    public void testCB05_futbolExcedeLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte futbol = crearTipoDeporte("Fútbol");
        Cancha cancha = crearCancha("Cancha CB05", futbol);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(11, 30)); // 150 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        try {
            invocarValidarReserva(r);
            fail("Se esperaba IllegalArgumentException por exceder 120 minutos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("120 minutos"));
        }
    }

    public void testCB06_futbolDentroDelLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte futbol = crearTipoDeporte("Fútbol");
        Cancha cancha = crearCancha("Cancha CB06", futbol);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(10, 30)); // 90 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        invocarValidarReserva(r); // no debe lanzar excepción
    }

    // ---------------------------------------------------------------
    // CB-07 / CB-08: Básquet, sobre y dentro del límite de 180 min
    // ---------------------------------------------------------------
    public void testCB07_basquetExcedeLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte basquet = crearTipoDeporte("Básquet");
        Cancha cancha = crearCancha("Cancha CB07", basquet);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(11, 30)); // 210 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        try {
            invocarValidarReserva(r);
            fail("Se esperaba IllegalArgumentException por exceder 180 minutos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("180 minutos"));
        }
    }

    public void testCB08_basquetDentroDelLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte basquet = crearTipoDeporte("Básquet");
        Cancha cancha = crearCancha("Cancha CB08", basquet);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(10, 0)); // 120 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        invocarValidarReserva(r); // no debe lanzar excepción
    }

    // ---------------------------------------------------------------
    // CB-09 / CB-10: deporte estándar, sobre y dentro del límite de 60 min
    // ---------------------------------------------------------------
    public void testCB09_estandarExcedeLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte tenis = crearTipoDeporte("Tenis"); // ni Fútbol ni Básquet -> rama estándar
        Cancha cancha = crearCancha("Cancha CB09", tenis);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(9, 30)); // 90 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        try {
            invocarValidarReserva(r);
            fail("Se esperaba IllegalArgumentException por exceder 60 minutos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("60 minutos"));
        }
    }

    public void testCB10_estandarDentroDelLimite() throws Throwable {
        login("admin", "admin");

        TipoDeporte tenis = crearTipoDeporte("Tenis");
        Cancha cancha = crearCancha("Cancha CB10", tenis);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(8, 45)); // 45 min

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);

        invocarValidarReserva(r); // no debe lanzar excepción
    }

    // ---------------------------------------------------------------
    // CB-11 / CB-12: asignación del estado por defecto
    // ---------------------------------------------------------------
    public void testCB11_estadoNulo_seAsignaActiva() throws Throwable {
        login("admin", "admin");

        TipoDeporte futbol = crearTipoDeporte("Fútbol");
        Cancha cancha = crearCancha("Cancha CB11", futbol);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 45));

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);
        r.setEstado(null);

        invocarValidarReserva(r);
        assertEquals("Activa", r.getEstado());
    }

    public void testCB12_estadoYaAsignado_noSeSobreescribe() throws Throwable {
        login("admin", "admin");

        TipoDeporte futbol = crearTipoDeporte("Fútbol");
        Cancha cancha = crearCancha("Cancha CB12", futbol);
        Horario horario = crearHorario(cancha, LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 45));

        Reserva r = new Reserva();
        r.setCancha(cancha);
        r.setHorario(horario);
        r.setEstado("Cancelada");

        invocarValidarReserva(r);
        assertEquals("Cancelada", r.getEstado());
    }
}
