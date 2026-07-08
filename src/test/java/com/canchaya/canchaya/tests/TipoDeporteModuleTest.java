package com.canchaya.canchaya.tests;

import org.junit.Test;
import org.openxava.tests.ModuleTestBase;

public class TipoDeporteModuleTest extends ModuleTestBase {

    public TipoDeporteModuleTest(String testName) {
        super(testName, "TipoDeporte");
    }

    @Test
    public void testAltaExitosa() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("nombre", "Fútbol " + System.nanoTime());
        setValue("descripcion", "Deporte de prueba");

        execute("CRUD.save");
        assertNoErrors();
    }

    @Test
    public void testAltaRechazadaPorCampoVacio() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("nombre", "");
        setValue("descripcion", "Sin nombre");

        execute("CRUD.save");
        assertError("required");
    }

    @Test
    public void testEdicion() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        String nombreOriginal = "Básquet " + System.nanoTime();
        setValue("nombre", nombreOriginal);
        setValue("descripcion", "Inicial");
        execute("CRUD.save");
        assertNoErrors();

        setValue("nombre", nombreOriginal + " Actualizado");
        execute("CRUD.save");
        assertNoErrors();
        assertValue("nombre", nombreOriginal + " Actualizado");
    }

    @Test
    public void testEliminacion() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("nombre", "Tenis " + System.nanoTime());
        setValue("descripcion", "Para eliminar");
        execute("CRUD.save");
        assertNoErrors();

        execute("CRUD.delete");
        assertNoErrors();
    }
}
