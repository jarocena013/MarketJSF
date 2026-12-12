package eredua.bean;

import javax.persistence.EntityManagerFactory;


import javax.persistence.Persistence;

import businessLogic.BLFacade;

import businessLogic.BLFacadeImplementation;
import dataAccess.HibernateDataAccess;

public class FacadeBean {
	private static FacadeBean singleton = new FacadeBean();
	private static BLFacade facadeInterface;

	private FacadeBean() {
		try {
			EntityManagerFactory emf = Persistence.createEntityManagerFactory("iraunkortasuna");
			facadeInterface = new BLFacadeImplementation(new HibernateDataAccess(emf));
		} catch (Exception e) {
			System.out.println("FacadeBean: negozioaren logika sortzean errorea: " + e.getMessage());
		}
	}

	public static BLFacade getBusinessLogic() {
		return facadeInterface;
	}
}