package es.upm.dit.aled.lab7;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;

/**
 * Servlet implementation class Baja
 */
@WebServlet("/baja") //servlet que atiende a la peticion /baja
public class Baja extends HttpServlet {
	
	@Override
	public void init() { //iniciar si no lo estaba ya un repositorio de pacientes. lo logico es que ya
			//este creado, pero si la maquina se acaba de resetear si 
		if(getServletContext().getAttribute("repo") == null)
			getServletContext().setAttribute("repo", new PacienteRepository(getServletContext()));
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 * explica la reaccion de la pagina web cuando pinchamos en el subapartado de Baja
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		/**
		 * 1. usan la plantilla original de baja.html al igual que en la clase Alta.java: lee toda la plantilla
		 * original y la guarda en un string pagina
		 */
		InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		
		String pagina = " ", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		/**
		 * 2. consulta el repositorio en bucle
		 */
		PacienteRepository repo = (PacienteRepository) getServletContext().getAttribute("repo"); //obetenemos el repositorio
			//en el objeto repo
		String options = " "; //string de opciones de momento vacio
		//recorremos todos los pacientes y uno por uno mientras haya pacinetes, crea una frase de tipo formulario desplegable
		
		for(Paciente p: repo.getPacientes()) {
			//por cada paciente concatenamos una nueva etiqueta options que almacenamos ahi y luego lo reemplazamos.
			options += "<option value='" + p.getDni() + "'>" + p.getNombre() + " " + p.getApellido() + "</option>\n";
		}
		pagina = pagina.replace("<option></option>", options);
		
		PrintWriter out = response.getWriter();
		response.setContentType("text/html");
		out.println(pagina);
		out.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 * nos programa la frase de xdni se ha dado de baja. es la reccion al submit del formulario para dar de baja
	 * tiene que borrar al paciente si es que estaba y adicionalmente indicar esa frase de exito o fracaso
	 * de esa accion.
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//1. Recuperar parámetros: obtener de la request el contenido del dni. Cuando alguien envia el formulario
			//envía el value que es el texto del dni (lo podeos ver en baja.html). en esa baja.html nos sale justo en la
			//linea anterior a ese <option> un <select name="pacinete">, es el valor para que el servidor le pida cosas. 
			//esto es para saber a qn ha querido borrar exactamente el cliente
		String dni = request.getParameter("paciente");
		
		//2. leer plantilla HTML:
		InputStream file = getServletContext().getResourceAsStream("/baja.html");
		InputStreamReader reader1 = new InputStreamReader(file);
		BufferedReader html = new BufferedReader(reader1);
		String pagina = " ", linea;
		while((linea = html.readLine()) != null)
			pagina += linea;
		
		//3. si encontramos al paciente hay que borrarlo y tbn tenemos que Rellenar el mensaje:
		//Obtenemos el repositorio:
		PacienteRepository repo = (PacienteRepository) getServletContext().getAttribute("repo");
		//cremos el mensaje vacio y luego le ponemos un contenido u otro en funcion de si al preguntarle al repositorio si 
			//encuentra ese paciebte me dice que si existe o que no
		String mensaje = " ";
		if(repo.findByDni(dni) != null) { //encontrado
			repo.removePaciente(dni); //borrarlo del repositorio/base de datos
			mensaje = "<h2 style = 'color: green; font: arial 10pt;'>El paciente con DNI "+ dni + " ha sido eliminado</h2>";
		} else {
			mensaje = "<h2 style = 'color: red; font: arial 10pt;'>El paciente con DNI "+ dni + " no está registrado</h2>";
		}
		//reemplazamos el <h2> vacio con esa nueva frase en funcion de si el paciente estaba o no registrado
		pagina = pagina.replace("<h2></h2>", mensaje);
		
		//4. Rellenar lista de pacientes actualizada:
		String options = " ";
		for(Paciente p: repo.getPacientes()) {
			options += "<option value= '"+p.getDni()+"'>"+p.getNombre()+" "+p.getApellido()+"</option>\n";
		}
		pagina = pagina.replace("<option></option>", options);
		
		//5. Enviar la respuesta:
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();
		out.println(pagina);
		out.close();
	}

	
	
}
