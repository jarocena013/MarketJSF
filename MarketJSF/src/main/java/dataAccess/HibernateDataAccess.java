package dataAccess;

import java.awt.Graphics2D;


import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;

import configuration.UtilDate;
import domain.Seller;
import domain.Sale;
import exceptions.FileNotUploadedException;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class HibernateDataAccess {
	private  EntityManager  db;
	private  EntityManagerFactory emf;
    private static final int baseSize = 160;

    private String basePath = "C:/MarketJSF/images/";

	 public HibernateDataAccess(EntityManagerFactory emf) {
	        this.emf = emf;
	        if (emf != null) {
	            this.db = emf.createEntityManager();
	        }
	    }
	    public void open() {
	        if (db == null || !db.isOpen()) {
	            if (emf != null) {
	                db = emf.createEntityManager();
	            } else {
	                System.err.println("¡Error grave! 'emf' es null dentro de HibernateDataAccess.open()");
	            }
	        }
	    }
	    
	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title of the product
	 * @param description of the product
	 * @param status 
	 * @param selling price
	 * @param category of a product
	 * @param publicationDate
	 * @return Product
 	 * @throws SaleAlreadyExistException if the same product already exists for the seller
	 * @throws ParamNullException 
	 */
	public Sale createSale(String title, String description, int status, float price,  Date pubDate, String sellerEmail, File file) throws  ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException, ParamNullException {
		
		System.out.println(">> HibernateDataAccess: createSale=> title= "+title+" seller="+sellerEmail);
		if (title==null || description==null || pubDate==null || sellerEmail==null)
			throw new ParamNullException("Parametroren bat null da");
		try {
			if(pubDate.before(UtilDate.trim(new Date()))) {
				throw new MustBeLaterThanTodayException("Datak gaurkoa baino lehenago izan behar du");
			}
			//if (file==null)
			//	throw new FileNotUploadedException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorFileNotUploadedException"));

			db.getTransaction().begin();
			
			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller.doesSaleExists( title)) {
				db.getTransaction().commit();
				throw new SaleAlreadyExistException("Dagoeneko existitzen da");
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);

			db.getTransaction().commit();
			System.out.println("sale stored "+sale+ " "+seller);

			return sale;
		} catch (NullPointerException e) {
			db.getTransaction().commit();
			return null;
		}	
	}
	
	/**
	 * This method retrieves all the products that contain a desc text in a title
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getSales(String desc) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		List<Sale> res = new ArrayList<Sale>();	
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1",Sale.class);   
		query.setParameter(1, "%"+desc+"%");
		
		List<Sale> sales = query.getResultList();
	 	 for (Sale sale:sales){
		   res.add(sale);
		  }
	 	return res;
	}
	
	/**
	 * This method retrieves the products that contain a desc text in a title and the publicationDate today or before
	 * 
	 * @param desc the text to search
	 * @return collection of products that contain desc in a title
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		List<Sale> res = new ArrayList<Sale>();	
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE ?1 AND s.pubDate <=?2",Sale.class);   
		query.setParameter(1, "%"+desc+"%");
		query.setParameter(2,pubDate);
		
		List<Sale> sales = query.getResultList();
	 	 for (Sale sale:sales){
		   res.add(sale);
		  }
	 	return res;
	}

	public BufferedImage getFile(String fileName) {
		File file=new File(basePath+fileName);
		BufferedImage targetImg=null;
		try {
             targetImg = rescale(ImageIO.read(file));
        } catch (IOException ex) {
            //Logger.getLogger(MainAppFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
		return targetImg;

	}
	
	public BufferedImage rescale(BufferedImage originalImage)
    {
		System.out.println("rescale "+originalImage);
        BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
        g.dispose();
        return resizedImage;
    }
	public boolean checkLogin(String email, String password) {
        Seller seller = db.find(Seller.class, email);
        if (seller != null && seller.getPassword().equals(password)) {
            return true;
        }
        return false;
    }

    public void registerSeller(String email,String name, String password) throws Exception {
        Seller existing = db.find(Seller.class, email);
        if (existing != null) {
            throw new Exception("Erabiltzailea lehendik existitzen da");
        }
        try {
            db.getTransaction().begin();
            Seller newDriver = new Seller(email,name, password);
            db.persist(newDriver);
            db.getTransaction().commit();
        } catch (Exception e) {
            if (db.getTransaction().isActive()) {
                db.getTransaction().rollback();
            }
            throw e;
        }
    }
	
	
	
	public void close(){
		db.close();
		System.out.println("DataAcess closed");
	}
	public List<Sale> getSalesDate(Date desc) {
		System.out.println(">> DataAccess: getProducts=> from= "+desc);

		List<Sale> res = new ArrayList<Sale>();	
		TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.pubDate =?1",Sale.class);   
		query.setParameter(1,desc);
		
		List<Sale> sales = query.getResultList();
	 	 for (Sale sale:sales){
		   res.add(sale);
		  }
	 	return res;
	}
}
