package fr.timeo.buildvcs;

import java.util.HashMap;
import java.util.Map;

public class RepositoryManager {
    private final Map<String, Repository> repositoryMap = new HashMap<>();

    public boolean init(String name, Selection selection){
        if (repositoryMap.containsKey(name)){
            return false;
        }
        Repository repository = new Repository(name, selection);
        repositoryMap.put(name, repository);
        return true;
    }

    public Repository getRepository(String name){
        return repositoryMap.get(name);
    }
}
