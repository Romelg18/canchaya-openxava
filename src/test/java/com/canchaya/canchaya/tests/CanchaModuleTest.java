package com.canchaya.canchaya.tests;

import javax.persistence.EntityManager;

import org.junit.Test;
import org.openxava.jpa.XPersistence;
import org.openxava.tests.ModuleTestBase;

import com.canchaya.canchaya.model.TipoDeporte;

public class CanchaModuleTest extends ModuleTestBase {

    public CanchaModuleTest(String testName) {
        super(testName, "Cancha");
    }

    @Test
    public void testAltaExitosa() throws Exception {
        login("admin", "admin");

        Long tipoDeporteId = crearTipoDeporte("Fútbol Test " + System.nanoTime());

        execute("CRUD.new");
        setValue("nombre", "Cancha " + System.nanoTime());
        setValue("tipoDeporte", tipoDeporteId.toString());
        setValue("ubicacion", "Sector Norte");
        setValue("capacidad", "4");
        setValue("estado", "Disponible");

        execute("CRUD.save");
        assertNoErrors();
    }

    @Test
    public void testAltaRechazadaPorCampoVacio() throws Exception {
        login("admin", "admin");

        Long tipoDeporteId = crearTipoDeporte("Voley Test " + System.nanoTime());

        execute("CRUD.new");
        setValue("nombre", "");
        setValue("tipoDeporte", tipoDeporteId.toString());
        setValue("ubicacion", "Sector Sur");
        setValue("capacidad", "6");

        execute("CRUD.save");
        assertError("required");
    }

    @Test
    public void testEdicion() throws Exception {
        login("admin", "admin");

        Long tipoDeporteId = crearTipoDeporte("Básquet Test " + System.nanoTime());

        execute("CRUD.new");
        String nombreOriginal = "Cancha Edit " + System.nanoTime();
        setValue("nombre", nombreOriginal);
        setValue("tipoDeporte", tipoDeporteId.toString());
        setValue("ubicacion", "Sector Este");
        setValue("capacidad", "8");
        setValue("estado", "Disponible");
        execute("CRUD.save");
        assertNoErrors();

        setValue("nombre", nombreOriginal + " Actualizada");
        execute("CRUD.save");
        assertNoErrors();
        assertValue("nombre", nombreOriginal + " Actualizada");
    }

    @Test
    public void testEliminacion() throws Exception {
        login("admin", "admin");

        Long tipoDeporteId = crearTipoDeporte("Tenis Test " + System.nanoTime());

        execute("CRUD.new");
        setValue("nombre", "Cancha Delete " + System.nanoTime());
        setValue("tipoDeporte", tipoDeporteId.toString());
        setValue("ubicacion", "Sector Oeste");
        setValue("capacidad", "2");
        setValue("estado", "Disponible");
        execute("CRUD.save");
        assertNoErrors();

        execute("CRUD.delete");
        assertNoErrors();
    }

    private Long crearTipoDeporte(String nombre) {
        EntityManager em = XPersistence.getManager();
        em.getTransaction().begin();
        TipoDeporte tipoDeporte = new TipoDeporte();
        tipoDeporte.setNombre(nombre);
        tipoDeporte.setDescripcion("Tipo de prueba");
        em.persist(tipoDeporte);
        em.getTransaction().commit();
        em.clear();
        return tipoDeporte.getId();
    }
}
