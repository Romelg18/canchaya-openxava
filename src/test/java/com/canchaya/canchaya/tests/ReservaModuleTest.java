package com.canchaya.canchaya.tests;

import org.openxava.tests.ModuleTestBase;

/**
 * Pruebas de caja negra para los casos de uso "Registrar Reserva"
 * y "Cancelar Reserva", ejecutadas sobre el módulo Reserva con
 * los datos iniciales del proyecto.
 */
public class ReservaModuleTest extends ModuleTestBase {

    public ReservaModuleTest(String testName) {
        super(testName, "Reserva");
    }

    // ---------------------------------------------------------------
    // UC-01: flujo principal — registrar una reserva válida
    // ---------------------------------------------------------------
    public void testUC01_registrarReservaExitosa() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("usuario.id", "2");   
        setValue("cancha.id", "1");    
        setValue("horario.id", "2");   
        execute("CRUD.save");

        assertNoErrors();
        assertValue("estado", "Activa");

        execute("CRUD.delete");
    }

    // ---------------------------------------------------------------
    // UC-03 / A2: la cancha ya está ocupada en ese horario
    // ---------------------------------------------------------------
    public void testUC03_rechazaReservaDuplicada() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("usuario.id", "2");    // otro usuario distinto al de la Reserva #1
        setValue("cancha.id", "1");
        setValue("horario.id", "1");    // ya ocupado por la Reserva semilla #1 (Activa)
        execute("CRUD.save");

        assertError("cancha ya está ocupada");
    }

    // ---------------------------------------------------------------
    // UC-05 / UC-06: cancelar una reserva activa y volver a reservar
    // el mismo horario una vez liberado
    // ---------------------------------------------------------------
    public void testUC05_UC06_cancelarYReReservar() throws Exception {
        login("admin", "admin");

        // Paso 1: registrar una reserva temporal para no afectar la Reserva semilla #1
        execute("CRUD.new");
        setValue("usuario.id", "1");
        setValue("cancha.id", "1");
        setValue("horario.id", "2"); // libre
        execute("CRUD.save");
        assertNoErrors();
        assertValue("estado", "Activa");

        // Paso 2 (UC-05): cancelar la reserva recién creada mediante la acción
        // "cancelar" (com.canchaya.canchaya.actions.CancelarReservaAction,
        // registrada en xava/controllers.xml sobre el controlador Reserva)
        execute("Reserva.cancelar");
        execute("CRUD.save");
        assertValue("estado", "Cancelada");

        // Paso 3 (UC-06): con el horario liberado, se puede volver a reservar
        execute("CRUD.new");
        setValue("usuario.id", "2");
        setValue("cancha.id", "1");
        setValue("horario.id", "2");
        execute("CRUD.save");
        assertNoErrors();
        assertValue("estado", "Activa");

        execute("CRUD.delete");
    }
}
