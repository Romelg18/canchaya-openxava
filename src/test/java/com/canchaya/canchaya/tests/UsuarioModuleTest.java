package com.canchaya.canchaya.tests;

import org.junit.Test;
import org.openxava.tests.ModuleTestBase;

public class UsuarioModuleTest extends ModuleTestBase {

    public UsuarioModuleTest(String testName) {
        super(testName, "Usuario");
    }

    @Test
    public void testAltaExitosa() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("nombre", "Usuario " + System.nanoTime());
        setValue("correo", "usuario@test.com");
        setValue("telefono", "999888777");

        execute("CRUD.save");
        assertNoErrors();
    }

    @Test
    public void testAltaRechazadaPorCampoVacio() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        setValue("nombre", "");
        setValue("correo", "sin-nombre@test.com");
        setValue("telefono", "123456789");

        execute("CRUD.save");
        assertError("required");
    }

    @Test
    public void testEdicion() throws Exception {
        login("admin", "admin");

        execute("CRUD.new");
        String nombreOriginal = "Usuario Edit " + System.nanoTime();
        setValue("nombre", nombreOriginal);
        setValue("correo", "edit@test.com");
        setValue("telefono", "111222333");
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
        setValue("nombre", "Usuario Delete " + System.nanoTime());
        setValue("correo", "delete@test.com");
        setValue("telefono", "444555666");
        execute("CRUD.save");
        assertNoErrors();

        execute("CRUD.delete");
        assertNoErrors();
    }
}
