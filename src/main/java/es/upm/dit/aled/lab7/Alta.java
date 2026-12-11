package es.upm.dit.aled.lab7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;



/**
 * Servlet implementation class Alta
 */
@WebServlet("/alta") //servlet que responde a peticiones de web tanto de tipo get como de tipo post de /alta
public class Alta extends HttpServlet {

    @Override
    public void init() { //crea en el contexto de la aplicacion un repositorio de pacientes que luego lo irá
    		//utilizando para ir guardando pacientes como en una pequeña base de datos. El método init el programa
    		//sabe que tiene que ejecutarlo al principio. 
    	//si no lo tiene crea un repositorio
    	if(getServletContext().getAttribute("repo") == null )
    		getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 * se jeecuta cunado un usario de la web pincha en el sbapartado de Alta.
	 * puede pareceer un poco inutil y que nos valiese con nuestro fichero html y ya esta, pero 
	 * esto no es asi porque ahora necesitmos que el subaapartado alta haga algo mas inteligente:
	 * cuando damos de alta a un paciente, a parte de que se guarde en la base de datos, necesitamos
	 * que salga una frase de que el paciente se ha dado de alta, o ya estaba dado de alta o algo
	 * del estilo. Y ese comportamiento adicional lo implementaremos en esta clase Alta.java, para que
	 * cuando se encuentre con unas etiquetas h2 de alta.html que tenemos vacias lo rellene con una
	 * de esas frases dependiendo de cual sea la situacion de ese paciente dado de alta.
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		/**
		 * Con estas 3 lineas lo que hacemos es preparar al ordenador para leer el fichero alta.html.
		 * loa brimos internamente en java para que sea capaz de leerlo líne a línea, así nuestro 
		 * ordenador es capaz de traducirlo a pagina web bonita y mostrarnos ese subapartado de 
		 * nuestra web
		 */
	    InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file); 
		BufferedReader html = new BufferedReader(reader1);
		
		/**
		 * Vamos leyendo linea a linea con estas 3 sentencias el fichero:
		 */
		String pagina = "", linea; //String para albergar la página entera (es decir, todo el 
			//código html), y al principio como es lógico estará vacio. Y linea nos alberga 
			//línea a linea este fichero html. coge una linea y luego otra, las va leyendo y 
			//las mete en un string mas largo. y sera ese ultimo string el que va a responder
			// o devolver al clinete para que pueda ver la pagina web completa. 
		while((linea = html.readLine()) != null)//si no es null significa que hay más lineas 
				//por leer.
			pagina += linea;
		
		/**
		 * Ahora se lo enviamos al servidor a través de la response ese string mas largo
		 */
		PrintWriter out = response.getWriter();//crea el objeto que escribira esa respuesta
		response.setContentType("text/html");//le digo que el contenido que va a escribir
			//es de tipo html, para que lo interprete bien
		out.println(pagina); //que escriba todo el string pagina que tiene todo el contenido
			//de alta.html
		out.close(); //cerramos
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response).
	 * una peticion de tipo post en esta practica correponderia con rellenar el formulario del 
	 * subapartado alta y darle a submit. Para guardar el paciente en la base de datos y añadir 
	 * esa frase extra, hacemos lo sigueinte:
	 * 
	 * Sabemos que esto de darle a submit es peticion de tipo post porque en alta.html, en la parte
	 * donde hemos desarrolado el formulario pusimos <form name= formulario" ... method="POST">
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//1. Recuperar parámetros del paciente que haya rellenado el formulario
		String nombre = request.getParameter("nombre");
		String apellidos = request.getParameter("apellidos");
		String dni = request.getParameter("dni");
		
		//2. Leer la plantilla HTML del mismo modo que en doGet:
		InputStream file = getServletContext().getResourceAsStream("/alta.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		String pagina = " ", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		//3. Rellenar el mensaje:
		/**
		 * 3.1 añadimos el paciente al repositorio si es que no estaba ya. para ello preguntamos al contexto
		 * que si tiene algun atributo que se llame repo, asi que obtenemos un acceso a él con repo
		 */
		PacienteRepository repo = (PacienteRepository) getServletContext().getAttribute("repo");
		if(repo.findByDni(dni) != null) //que busque por dni el que ha metido el usuario
			//3.2 reemplazamos el texto que habia en h2 vacio por esa otra frase
			pagina = pagina.replace("<h2></h2>", "<h2>El paciente con DNI "+dni+" ya existe</h2>");
		else {
			//creamos un objeto paciente con los parametros guardados en el 1.
			Paciente p = new Paciente(nombre, apellidos, dni);
			repo.addPaciente(p);
			pagina = pagina.replace("<h2></h2>", "<h2>El paciente se ha dado de alta</h2>");
		}
		
		//4. Enviar la respuesta:
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		out.println(pagina);
		out.close();
	}
}
