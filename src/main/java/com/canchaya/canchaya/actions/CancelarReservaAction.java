package com.canchaya.canchaya.actions;

import org.openxava.actions.ViewBaseAction;

/**
 * Acción que permite cancelar una reserva desde la interfaz de usuario,
 * siguiendo las convenciones del proyecto sin modificar la entidad Reserva.
 */
public class CancelarReservaAction extends ViewBaseAction {

    public void execute() throws Exception {
        String estadoActual = (String) getView().getValue("estado");
        if ("Cancelada".equals(estadoActual)) {
            addError("reserva_ya_cancelada");
            return;
        }
        getView().setValue("estado", "Cancelada");
        addMessage("reserva_cancelada");
    }
}
