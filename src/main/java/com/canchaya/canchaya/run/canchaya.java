package com.canchaya.canchaya.run;

import org.openxava.util.*;

/**
 * Execute this class to start the application.
 */

public class canchaya {

	public static void main(String[] args) throws Exception {
		DBServer.start("canchaya-db"); // To use your own database comment this line and configure src/main/webapp/META-INF/context.xml
		AppServer.run("canchaya"); // Use AppServer.run("") to run in root context
	}

}
