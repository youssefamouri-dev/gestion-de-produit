package app;

public class Produit {
	private int idproduit;
	private String desc;
	private float prix;
	public Produit(int idproduit, String desc, float prix) {
		super();
		this.idproduit = idproduit;
		this.desc = desc;
		this.prix = prix;
	}
	public int getIdproduit() {
		return idproduit;
	}
	public void setIdproduit(int idproduit) {
		this.idproduit = idproduit;
	}
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	public float getPrix() {
		return prix;
	}
	public void setPrix(float prix) {
		this.prix = prix;
	}


}
