package Model;

import java.util.LinkedList;

public abstract class DAO<E>{

    public abstract boolean salvar(E obj);
    public abstract boolean excluir(int id);
    public abstract int buscarID(E obj);


}