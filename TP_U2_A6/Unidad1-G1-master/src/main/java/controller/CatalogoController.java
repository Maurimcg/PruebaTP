package controller;

import database.CatalogoDAO;
import exception.AppException;
import java.util.ArrayList;
import java.util.List;
import model.ItemCatalogo;

public class CatalogoController
{
    private  CatalogoDAO catalogoDAO = new  CatalogoDAO();
    
    public List<ItemCatalogo> obtenerCarreras() throws AppException
    {
        List<ItemCatalogo> carreras = new ArrayList<>();
        carreras.add(new ItemCatalogo(0,"Seleccione una carrera"));
        carreras.addAll(catalogoDAO.obtenerCarreras());
        return carreras;
    }

    public List<ItemCatalogo> obtenerMaterias() throws AppException
    {
        return catalogoDAO.obtenerMaterias();
    }

}
