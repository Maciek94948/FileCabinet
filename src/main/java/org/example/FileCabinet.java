package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class FileCabinet implements Cabinet {
    private List<Folder> folders;


    @Override
    public Optional<Folder> findFolderByName(String name) {
        List<Folder> result = new ArrayList<>();


        checkFolderTree(folders,
                folder -> folder.getName().equals(name),
                folder -> {
                    if (result.isEmpty()) {
                        result.add(folder);
                    }
                });


        return result.stream().findAny();

    }

    @Override
    public List<Folder> findFoldersBySize(String size) {
        List<Folder> result = new ArrayList<>();

        checkFolderTree(folders,
                folder -> folder.getSize().equals(size),
                result::add);
        return result;
    }

    @Override
    public int count() {
        AtomicInteger counter = new AtomicInteger();
        checkFolderTree(folders,
                folder -> true,
                folder -> counter.getAndIncrement());

        return counter.get();
    }

    private void checkFolderTree(List<Folder> folders, Predicate<Folder> predicate, Consumer<Folder> consumer) {

        for (Folder f : folders) {
            if (predicate.test(f)) {
                consumer.accept(f);
            }

            if (f instanceof MultiFolder) {
                MultiFolder mf = (MultiFolder) f;
                checkFolderTree(mf.getFolders(), predicate, consumer);
            }
        }
    }

}
