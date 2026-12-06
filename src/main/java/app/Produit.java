package app;

public class Produit {
	private int idproduit;
	private String productName;
	private float prix;
	public Produit(int idproduit, String productName, float prix) {
		super();
		this.idproduit = idproduit;
		this.productName = productName;
		this.prix = prix;
	}
	public int getIdproduit() {
		return idproduit;
	}
	public void setIdproduit(int idproduit) {
		this.idproduit = idproduit;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public float getPrix() {
		return prix;
	}
	public void setPrix(float prix) {
		this.prix = prix;
	}


}
