package com.mechnikitachi.miplorer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;7о89т8гин7и8низмҳнн85п
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import androidб7л7д7дд77д7жж7.widget.LinearLayout;
import android.widgeомозслпслеслвгкплt.Spinner;
import android.widget.TextView;
import android.widт7ьшь7ьл8get.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.utгдгil.concurrent.ExecutorService;
import java.util.concurreщд7д8д7д8nt.Executors;

public class MainActivity extends AppCompatActivity {
    private static final int SORT_NAME=0, SORT_SIZE=1, SORT_DATE=2, SORT_TYPE=3;
    private final List<TabState> tabStates=new ArrayList<>();
    private final List<Entry> visibleFiles=new ArrayList<>();
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    private int activeTab;
    private boolean gridMode;
    private RecyclerView recycler;
    private FileAdapter adapter;
    private EditText search;
    private TextView path;
    private LinearLayout tabs;
    private Spinner sort;
    private Uri selectedTree;
    private final Map<String,Entry> selected=new LinkedHashMap<>();
    private final List<Entry> clipboard=new ArrayList<>();
    private boolean clipboardCut;
    private TextView selectionInfo;
    private Button copyButton,cutButton,pasteButton,trashButton,restoreButton;
    private Button favoriteButton,historyButton,propertiesButton;
    private final AtomicBoolean cancelOperation=new AtomicBoolean(false);
    private boolean operationRunning;
    private ActivityResultLauncher<Uri> treePicker;

    private static class Entry {
        final File file; final DocumentFile document;
        Entry(File f){file=f;document=null;} Entry(DocumentFile d){file=null;document=d;}
        String name(){return file!=null?file.getName():document.getName();}
        boolean directory(){return file!=null?file.isDirectory():document.isDirectory();}
        long size(){return file!=null?file.length():document.length();}
        long modified(){return file!=null?file.lastModified():document.lastModified();}
    }
    private static class TabState {
        File directory; DocumentFile documentDirectory;
        TabState(File f){directory=f;} TabState(DocumentFile d){documentDirectory=d;}
        boolean isSaf(){return documentDirectory!=null;}
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state); setContentView(R.layout.activity_main);
        recycler=findViewById(R.id.files); search=findViewById(R.id.search); path=findViewById(R.id.path); tabs=findViewById(R.id.tabs); sort=findViewById(R.id.sort);
        adapter=new FileAdapter(); recycler.setAdapter(adapter); recycler.setLayoutManager(new LinearLayoutManager(this));
        treePicker=registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(),uri->{
            if(uri==null)return;
            try{
                getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                selectedTree=uri; getPreferences(MODE_PRIVATE).edit().putString("tree_uri",uri.toString()).apply();
                DocumentFile root=DocumentFile.fromTreeUri(this,uri);
                if(root!=null&&root.canRead()){tabStates.clear();tabStates.add(new TabState(root));activeTab=0;renderTabs();refresh();}
            }catch(SecurityException e){toast("Не удалось сохранить разрешение на папку");}
        });
        String saved=getPreferences(MODE_PRIVATE).getString("tree_uri",null);
        if(saved!=null)try{selectedTree=Uri.parse(saved);DocumentFile root=DocumentFile.fromTreeUri(this,selectedTree);if(root!=null&&root.canRead())tabStates.add(new TabState(root));}catch(RuntimeException ignored){}
        if(tabStates.isEmpty())tabStates.add(new TabState(getFilesDir()));
        ArrayAdapter<String> sortAdapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Имя","Размер","Дата","Тип"});sort.setAdapter(sortAdapter);
        sort.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){refresh();}});
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){refresh();} public void afterTextChanged(Editable e){}});
        findViewById(R.id.addTab).setOnClickListener(v->addTab());
        findViewById(R.id.chooseFolder).setOnClickListener(v->treePicker.launch(selectedTree));
        findViewById(R.id.viewMode).setOnClickListener(v->toggleView());
        findViewById(R.id.newFolder).setOnClickListener(v->createFolder());
        selectionInfo=findViewById(R.id.selectionInfo);copyButton=findViewById(R.id.copySelected);cutButton=findViewById(R.id.cutSelected);pasteButton=findViewById(R.id.pasteSelected);trashButton=findViewById(R.id.trashSelected);restoreButton=findViewById(R.id.restoreTrash);
        favoriteButton=findViewById(R.id.favoriteCurrent);historyButton=findViewById(R.id.operationHistory);propertiesButton=findViewById(R.id.propertiesSelected);
        copyButton.setOnClickListener(v->putClipboard(false));cutButton.setOnClickListener(v->putClipboard(true));pasteButton.setOnClickListener(v->pasteClipboard());trashButton.setOnClickListener(v->trashSelected());restoreButton.setOnClickListener(v->showTrash());
        favoriteButton.setOnClickListener(v->showFavorites());favoriteButton.setOnLongClickListener(v->{toggleFavoriteCurrent();return true;});historyButton.setOnClickListener(v->showOperationHistory());propertiesButton.setOnClickListener(v->showSelectedProperties());updateSelectionBar();
        renderTabs();refresh();
    }

    private TabState current(){return tabStates.get(activeTab);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void addTab(){TabState c=current();tabStates.add(c.isSaf()?new TabState(DocumentFile.fromTreeUri(this,selectedTree)):new TabState(c.directory));activeTab=tabStates.size()-1;search.setText("");renderTabs();refresh();}
    private void selectTab(int i){activeTab=i;search.setText("");renderTabs();refresh();}
    private void closeTab(int i){if(tabStates.size()==1){toast("Нужна хотя бы одна вкладка");return;}tabStates.remove(i);if(activeTab>i)activeTab--;else if(activeTab>=tabStates.size())activeTab=tabStates.size()-1;renderTabs();refresh();}
    private void renderTabs(){tabs.removeAllViews();for(int i=0;i<tabStates.size();i++){final int n=i;LinearLayout chip=new LinearLayout(this);chip.setGravity(Gravity.CENTER_VERTICAL);chip.setPadding(10,2,4,2);chip.setBackgroundColor(i==activeTab?0xFF51466A:0xFF303030);TextView label=new TextView(this);label.setText("Вкладка "+(i+1));label.setTextColor(-1);label.setPadding(5,9,8,9);label.setOnClickListener(v->selectTab(n));TextView close=new TextView(this);close.setText("×");close.setTextSize(18);close.setTextColor(0xFFDDDDDD);close.setPadding(8,4,8,4);close.setOnClickListener(v->closeTab(n));chip.addView(label);chip.addView(close);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(0,4,7,4);tabs.addView(chip,lp);}}
    private void toggleView(){gridMode=!gridMode;recycler.setLayoutManager(gridMode?new GridLayoutManager(this,2):new LinearLayoutManager(this));((Button)findViewById(R.id.viewMode)).setText(gridMode?"Список":"Сетка");adapter.notifyDataSetChanged();}

    private void refresh(){if(adapter==null||tabStates.isEmpty())return;TabState t=current();path.setText(t.isSaf()?t.documentDirectory.getName():t.directory.getAbsolutePath());visibleFiles.clear();String q=search.getText()==null?"":search.getText().toString().trim().toLowerCase(Locale.ROOT);
        if(t.isSaf()){DocumentFile[] a=t.documentDirectory.listFiles();for(DocumentFile d:a)if(d.getName()!=null&&d.getName().toLowerCase(Locale.ROOT).contains(q))visibleFiles.add(new Entry(d));}
        else{File[] a=t.directory.listFiles();if(a!=null)for(File f:a)if(!f.getName().equals(".miplorer_trash")&&f.getName().toLowerCase(Locale.ROOT).contains(q))visibleFiles.add(new Entry(f));}
        int mode=sort.getSelectedItemPosition();Comparator<Entry> cmp;
        if(mode==SORT_SIZE)cmp=Comparator.comparingLong(Entry::size);else if(mode==SORT_DATE)cmp=Comparator.comparingLong(Entry::modified).reversed();else if(mode==SORT_TYPE)cmp=Comparator.comparing(e->extension(e.name()));else cmp=Comparator.comparing(e->e.name().toLowerCase(Locale.ROOT));
        visibleFiles.sort((a,b)->a.directory()!=b.directory()?(a.directory()?-1:1):cmp.compare(a,b));adapter.notifyDataSetChanged();
    }
    private String extension(String n){int d=n.lastIndexOf('.');return d<0?"":n.substring(d+1).toLowerCase(Locale.ROOT);}
    private void navigate(Entry e){if(e.directory()){if(e.document!=null)current().documentDirectory=e.document;else current().directory=e.file;search.setText("");refresh();}else openFile(e);}
    private void openFile(Entry e){if(e.directory()){navigate(e);return;}try{Uri uri;String type;if(e.document!=null){uri=e.document.getUri();type=getContentResolver().getType(uri);}else{uri=FileProvider.getUriForFile(this,getPackageName()+".files",e.file);type=getContentResolver().getType(uri);}Intent in=new Intent(Intent.ACTION_VIEW);in.setDataAndType(uri,type==null?"*/*":type);in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(in,"Открыть файл"));}catch(Exception ex){toast("Не удалось открыть файл: нет подходящего приложения или доступа");}}

    private void createFolder(){EditText input=field("Имя новой папки");new AlertDialog.Builder(this).setTitle("Создать папку").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Создать",(d,w)->{TabState target=current();String name=input.getText().toString().trim();runOperation(()->{validateName(name);boolean ok=target.isSaf()?target.documentDirectory.createDirectory(name)!=null:new File(target.directory,name).mkdir();if(!ok)throw new IOException("Не удалось создать папку");},"Папка создана");}).show();}
    private void showActions(Entry e){String[] actions=e.directory()?new String[]{"Открыть","Переименовать","Копировать в…","Переместить в…","Удалить"}:new String[]{"Открыть","Переименовать","Копировать в…","Переместить в…","Удалить"};new AlertDialog.Builder(this).setTitle(e.name()).setItems(actions,(d,which)->{if(which==0)navigate(e);else if(which==1)rename(e);else if(which==2)chooseDestination(e,false);else if(which==3)chooseDestination(e,true);else confirmDelete(e);}).show();}
    private void rename(Entry e){EditText input=field(e.name());new AlertDialog.Builder(this).setTitle("Переименовать").setView(input).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->runOperation(()->{String name=input.getText().toString().trim();validateName(name);boolean ok=e.document!=null?e.document.renameTo(name):e.file.renameTo(new File(e.file.getParentFile(),name));if(!ok)throw new IOException("Переименование не выполнено");},"Переименовано")).show();}
    private void confirmDelete(Entry e){new AlertDialog.Builder(this).setTitle("Удалить «"+e.name()+"»?").setMessage("Операцию нельзя отменить.").setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->runOperation(()->{boolean ok=e.document!=null?deleteDocument(e.document):deleteFile(e.file);if(!ok)throw new IOException("Не удалось удалить объект");},"Удалено")).show();}
    private EditText field(String value){EditText x=new EditText(this);x.setSingleLine(true);x.setText(value);x.setSelection(x.length());int pad=(int)(18*getResources().getDisplayMetrics().density);x.setPadding(pad,pad,pad,pad);return x;}
    private void validateName(String n)throws IOException{if(n.isEmpty()||n.equals(".")||n.equals("..")||n.contains("/")||n.contains("\\"))throw new IOException("Недопустимое имя");}

    private void chooseDestination(Entry source,boolean move){TabState t=current();if(t.isSaf())chooseSafDestination(source,move,t.documentDirectory);else chooseLocalDestination(source,move,t.directory);}
    private void chooseLocalDestination(Entry source,boolean move,File dir){File[] dirs=dir.listFiles(File::isDirectory);List<File> choices=new ArrayList<>();if(dirs!=null)for(File f:dirs)choices.add(f);String[] labels=new String[choices.size()+1];labels[0]="Выбрать эту папку: "+dir.getName();for(int i=0;i<choices.size();i++)labels[i+1]="📁 "+choices.get(i).getName();new AlertDialog.Builder(this).setTitle("Назначение: "+dir.getName()).setItems(labels,(dialog,index)->{if(index==0)runOperation(()->transfer(source,new Entry(dir),move),move?"Перемещено":"Скопировано");else chooseLocalDestination(source,move,choices.get(index-1));}).setNegativeButton("Отмена",null).show();}
    private void chooseSafDestination(Entry source,boolean move,DocumentFile dir){DocumentFile[] dirs=dir.listFiles();List<DocumentFile> choices=new ArrayList<>();for(DocumentFile f:dirs)if(f.isDirectory())choices.add(f);String[] labels=new String[choices.size()+1];labels[0]="Выбрать эту папку: "+dir.getName();for(int i=0;i<choices.size();i++)labels[i+1]="📁 "+choices.get(i).getName();new AlertDialog.Builder(this).setTitle("Назначение: "+dir.getName()).setItems(labels,(dialog,index)->{if(index==0)runOperation(()->transfer(source,new Entry(dir),move),move?"Перемещено":"Скопировано");else chooseSafDestination(source,move,choices.get(index-1));}).setNegativeButton("Отмена",null).show();}

    private interface Work{void run()throws Exception;}
    private void runOperation(Work work,String success){
        if(operationRunning){toast("Дождись завершения текущей операции");return;}
        operationRunning=true;
        cancelOperation.set(false);
        android.app.ProgressDialog progress=new android.app.ProgressDialog(this);progress.setTitle("Файловая операция");progress.setMessage("Подождите…");progress.setProgressStyle(android.app.ProgressDialog.STYLE_SPINNER);progress.setCancelable(false);progress.setButton(android.app.ProgressDialog.BUTTON_NEGATIVE,"Отмена",(d,w)->cancelOperation.set(true));progress.show();
        io.execute(()->{String error=null;try{work.run();}catch(Exception e){error=e.getMessage()==null?"Ошибка операции":e.getMessage();}final String result=error;runOnUiThread(()->{operationRunning=false;if(!isFinishing()&&!isDestroyed()){progress.dismiss();String message=result==null?success:"Ошибка: "+result;OperationHistory.add(this,message);toast(message);refresh();}else progress.dismiss();});});
    }
    private void toggleFavoriteCurrent(){
        TabState t=current();String locator=t.isSaf()?t.documentDirectory.getUri().toString():t.directory.getAbsolutePath();String type=t.isSaf()?"saf":"file";String tree=t.isSaf()&&selectedTree!=null?selectedTree.toString():"";String label=t.isSaf()?t.documentDirectory.getName():t.directory.getName();
        boolean added=FavoriteStore.toggle(this,type,locator,tree,label);favoriteButton.setText(added?"★ Избранное":"☆ В избранное");toast(added?"Папка добавлена в избранное":"Папка удалена из избранного");
    }

    private void showFavorites(){
        List<FavoriteStore.Item> items=FavoriteStore.get(this);if(items.isEmpty()){toast("Избранное пока пусто");return;}String[] labels=new String[items.size()];for(int i=0;i<items.size();i++)labels[i]=items.get(i).label;
        new AlertDialog.Builder(this).setTitle("Избранное").setItems(labels,(dialog,index)->{FavoriteStore.Item item=items.get(index);try{if("file".equals(item.type)){File f=new File(item.locator);if(!f.isDirectory()||!f.canRead())throw new IOException("Папка недоступна");current().directory=f;current().documentDirectory=null;}else{DocumentFile root=DocumentFile.fromTreeUri(this,Uri.parse(item.tree));DocumentFile d=findDocument(root,Uri.parse(item.locator));if(d==null||!d.isDirectory()||!d.canRead())throw new IOException("Папка недоступна");current().documentDirectory=d;current().directory=null;}search.setText("");refresh();}catch(Exception e){toast("Не удалось открыть избранную папку");}}).setNeutralButton("Управление",(d,w)->manageFavorites()).setNegativeButton("Закрыть",null).show();
    }

    private DocumentFile findDocument(DocumentFile parent,Uri target){
        if(parent==null)return null;if(parent.getUri().equals(target))return parent;if(!parent.isDirectory())return null;DocumentFile[] children=parent.listFiles();for(DocumentFile child:children){if(child.getUri().equals(target))return child;if(child.isDirectory()){DocumentFile found=findDocument(child,target);if(found!=null)return found;}}return null;
    }

    private void manageFavorites(){
        List<FavoriteStore.Item> items=FavoriteStore.get(this);if(items.isEmpty()){toast("Избранное пусто");return;}String[] labels=new String[items.size()];for(int i=0;i<items.size();i++)labels[i]=items.get(i).label;
        new AlertDialog.Builder(this).setTitle("Удалить из избранного").setItems(labels,(d,index)->{FavoriteStore.remove(this,items.get(index).locator);toast("Удалено из избранного");}).setNegativeButton("Закрыть",null).show();
    }

    private void showSelectedProperties(){
        if(selected.size()!=1)return;Entry e=selected.values().iterator().next();String type=e.directory()?"Папка":"Файл";String size=e.directory()?"Не вычислялся":android.text.format.Formatter.formatFileSize(this,e.size());String date=e.modified()>0?DateFormat.getDateTimeInstance().format(new Date(e.modified())):"Неизвестно";String location=e.document!=null?e.document.getUri().toString():e.file.getAbsolutePath();String access=e.document!=null?(e.document.canRead()?"Чтение":"Нет чтения"):(e.file.canRead()?"Чтение":"Нет чтения");
        String details="Имя: "+e.name()+"\nТип: "+type+"\nРазмер: "+size+"\nИзменён: "+date+"\nДоступ: "+access+"\nРасположение: "+location;
        new AlertDialog.Builder(this).setTitle("Свойства").setMessage(details).setPositiveButton("Закрыть",null).show();
    }

    private void showOperationHistory(){
        List<String> entries=OperationHistory.get(this);if(entries.isEmpty()){toast("История операций пуста");return;}String[] rows=entries.toArray(new String[0]);new AlertDialog.Builder(this).setTitle("История операций").setItems(rows,null).setNeutralButton("Очистить",(d,w)->{OperationHistory.clear(this);toast("История очищена");}).setNegativeButton("Закрыть",null).show();
    }

    private String key(Entry e){return e.document!=null?e.document.getUri().toString():e.file.getAbsolutePath();}
    private void toggleSelected(Entry e){String k=key(e);if(selected.containsKey(k))selected.remove(k);else selected.put(k,e);updateSelectionBar();adapter.notifyDataSetChanged();}
    private void updateSelectionBar(){if(selectionInfo==null)return;selectionInfo.setText("Выбрано: "+selected.size()+(clipboard.isEmpty()?"":"  •  Буфер: "+clipboard.size()+(clipboardCut?" (вырезано)":" (скопировано)")));boolean has=!selected.isEmpty();copyButton.setEnabled(has);cutButton.setEnabled(has);trashButton.setEnabled(has);pasteButton.setEnabled(!clipboard.isEmpty());propertiesButton.setEnabled(selected.size()==1);}
    private List<Entry> selectedSnapshot(){return new ArrayList<>(selected.values());}
    private void putClipboard(boolean cut){if(selected.isEmpty()){toast("Сначала выбери файлы");return;}clipboard.clear();clipboard.addAll(selectedSnapshot());clipboardCut=cut;selected.clear();updateSelectionBar();adapter.notifyDataSetChanged();toast(cut?"Добавлено в буфер для перемещения":"Добавлено в буфер для копирования");}
    private void pasteClipboard(){if(clipboard.isEmpty())return;List<Entry> items=new ArrayList<>(clipboard);TabState target=current();runOperation(()->{for(Entry e:items){checkCancelled();transfer(e,target.isSaf()?new Entry(target.documentDirectory):new Entry(target.directory),clipboardCut);}clipboard.clear();clipboardCut=false;runOnUiThread(this::updateSelectionBar);},clipboardCut?"Перемещение завершено":"Копирование завершено");}
    private void trashSelected(){if(selected.isEmpty())return;List<Entry> items=selectedSnapshot();new AlertDialog.Builder(this).setTitle("Переместить в корзину?").setMessage("Файлы можно будет восстановить из внутренней корзины MIPlorer.").setNegativeButton("Отмена",null).setPositiveButton("В корзину",(d,w)->runOperation(()->{File trash=new File(getFilesDir(),".miplorer_trash");if(!trash.exists()&&!trash.mkdirs())throw new IOException("Не удалось создать корзину");for(Entry e:items){checkCancelled();File target=uniqueFile(trash,e.name());if(e.document!=null)copyDocumentToFile(e.document,target);else copyFileTree(e.file,target);boolean ok=e.document!=null?deleteDocument(e.document):deleteFile(e.file);if(!ok){deleteFile(target);throw new IOException("Не удалось убрать исходный объект");}}selected.clear();runOnUiThread(this::updateSelectionBar);},"Перемещено в корзину")).show();}
    private void showTrash(){File trash=new File(getFilesDir(),".miplorer_trash");File[] entries=trash.listFiles();if(entries==null||entries.length==0){toast("Корзина пуста");return;}String[] names=new String[entries.length];for(int i=0;i<entries.length;i++)names[i]=entries[i].getName();new AlertDialog.Builder(this).setTitle("Корзина — восстановить").setItems(names,(d,index)->{File item=entries[index];TabState target=current();runOperation(()->{Entry src=new Entry(item);transfer(src,target.isSaf()?new Entry(target.documentDirectory):new Entry(target.directory),false);if(!deleteFile(item))throw new IOException("Восстановлено, но копия осталась в корзине");},"Файл восстановлен");}).setNegativeButton("Закрыть",null).show();}
    private String uniqueDocumentName(DocumentFile dir,String name){String candidate=name;String base=name,ext="";int dot=name.lastIndexOf('.');if(dot>0){base=name.substring(0,dot);ext=name.substring(dot);}int i=1;while(dir.findFile(candidate)!=null)candidate=base+" ("+i+++ ")"+ext;return candidate;}
    private File uniqueFile(File dir,String name){File f=new File(dir,name);if(!f.exists())return f;String base=name,ext="";int dot=name.lastIndexOf('.');if(dot>0){base=name.substring(0,dot);ext=name.substring(dot);}int i=1;do{f=new File(dir,base+" ("+i+++")"+ext);}while(f.exists());return f;}
    private void checkCancelled()throws IOException{if(cancelOperation.get())throw new IOException("Операция отменена; уже обработанные элементы могли остаться на месте назначения");}

    private void transfer(Entry source,Entry destination,boolean move)throws Exception{
        ensureDestinationSafe(source,destination);
        if(source.document==null&&destination.document==null){File target=uniqueFile(destination.file,source.name());copyFileTree(source.file,target);if(move&&!deleteFile(source.file)){deleteFile(target);throw new IOException("Копирование выполнено, но исходник удалить не удалось");}return;}
        if(source.document!=null&&destination.document!=null){DocumentFile target=copyDocument(source.document,destination.document);if(target==null)throw new IOException("Копирование не удалось");if(move&&!deleteDocument(source.document)){deleteDocument(target);throw new IOException("Копирование выполнено, но исходник удалить не удалось");}return;}
        if(source.document!=null){File target=uniqueFile(destination.file,source.name());copyDocumentToFile(source.document,target);if(move&&!deleteDocument(source.document)){deleteFile(target);throw new IOException("Не удалось удалить исходник");}return;}
        DocumentFile target=copyFileToDocument(source.file,destination.document);if(target==null)throw new IOException("Копирование не удалось");if(move&&!deleteFile(source.file)){deleteDocument(target);throw new IOException("Не удалось удалить исходник");}
    }

    private void ensureDestinationSafe(Entry source,Entry destination)throws IOException{
        if(source.directory()&&source.document==null&&destination.document==null){
            String sourcePath=source.file.getCanonicalPath();
            String destinationPath=destination.file.getCanonicalPath();
            if(destinationPath.equals(sourcePath)||destinationPath.startsWith(sourcePath+File.separator))throw new IOException("Нельзя копировать папку внутрь самой себя");
        }
        if(source.directory()&&source.document!=null&&destination.document!=null){
            DocumentFile cursor=destination.document;
            while(cursor!=null){
                if(cursor.getUri().equals(source.document.getUri()))throw new IOException("Нельзя копировать папку внутрь самой себя");
                cursor=cursor.getParentFile();
            }
        }
    }
    private void copyFileTree(File src,File dst)throws IOException{checkCancelled();if(src.isDirectory()){if(!dst.mkdir())throw new IOException("Не удалось создать "+dst.getName());File[] list=src.listFiles();if(list!=null)for(File f:list)copyFileTree(f,new File(dst,f.getName()));}else{try(InputStream in=new FileInputStream(src);OutputStream out=new java.io.FileOutputStream(dst)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}}}
    private DocumentFile copyDocument(DocumentFile src,DocumentFile parent)throws IOException{checkCancelled();DocumentFile out;if(src.isDirectory()){out=parent.createDirectory(uniqueDocumentName(parent,src.getName()));if(out==null)throw new IOException("Не удалось создать папку");for(DocumentFile child:src.listFiles())copyDocument(child,out);}else{String type=getContentResolver().getType(src.getUri());out=parent.createFile(type==null?"application/octet-stream":type,uniqueDocumentName(parent,src.getName()));if(out==null)throw new IOException("Не удалось создать файл");try(InputStream in=getContentResolver().openInputStream(src.getUri());OutputStream stream=getContentResolver().openOutputStream(out.getUri())){if(in==null||stream==null)throw new IOException("Нет доступа к содержимому");byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)stream.write(b,0,n);}}return out;}
    private void copyDocumentToFile(DocumentFile src,File dst)throws IOException{checkCancelled();if(src.isDirectory()){if(!dst.mkdir())throw new IOException("Не удалось создать папку");for(DocumentFile child:src.listFiles())copyDocumentToFile(child,new File(dst,child.getName()));}else try(InputStream in=getContentResolver().openInputStream(src.getUri());OutputStream out=new java.io.FileOutputStream(dst)){if(in==null)throw new IOException("Нет доступа к файлу");byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}}
    private DocumentFile copyFileToDocument(File src,DocumentFile parent)throws IOException{checkCancelled();DocumentFile out;if(src.isDirectory()){out=parent.createDirectory(uniqueDocumentName(parent,src.getName()));if(out==null)throw new IOException("Не удалось создать папку");File[] children=src.listFiles();if(children!=null)for(File child:children)copyFileToDocument(child,out);}else{String type=getContentResolver().getType(Uri.fromFile(src));out=parent.createFile(type==null?mime(src.getName()):type,uniqueDocumentName(parent,src.getName()));if(out==null)throw new IOException("Не удалось создать файл");try(InputStream in=new FileInputStream(src);OutputStream stream=getContentResolver().openOutputStream(out.getUri())){if(stream==null)throw new IOException("Нет доступа к назначению");byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)stream.write(b,0,n);}}return out;}
    private String mime(String n){String ext=extension(n);if(ext.equals("jpg")||ext.equals("jpeg"))return"image/jpeg";if(ext.equals("png"))return"image/png";if(ext.equals("pdf"))return"application/pdf";if(ext.equals("txt"))return"text/plain";if(ext.equals("zip"))return"application/zip";return"application/octet-stream";}
    private boolean deleteFile(File f){if(f.isDirectory()){File[] a=f.listFiles();if(a!=null)for(File c:a)if(!deleteFile(c))return false;}return f.delete();}
    private boolean deleteDocument(DocumentFile f){if(f.isDirectory())for(DocumentFile c:f.listFiles())if(!deleteDocument(c))return false;return f.delete();}

    @Override public void onBackPressed(){if(!selected.isEmpty()){selected.clear();updateSelectionBar();adapter.notifyDataSetChanged();return;}TabState t=current();if(t.isSaf()){DocumentFile parent=t.documentDirectory.getParentFile();if(parent!=null){t.documentDirectory=parent;search.setText("");refresh();}else super.onBackPressed();}else{File parent=t.directory.getParentFile();if(parent!=null&&parent.canRead()){t.directory=parent;search.setText("");refresh();}else super.onBackPressed();}}
    @Override protected void onDestroy(){super.onDestroy();cancelOperation.set(true);io.shutdown();}

    private class FileAdapter extends RecyclerView.Adapter<FileAdapter.Holder>{
        class Holder extends RecyclerView.ViewHolder{TextView name,details,more;Holder(View v){super(v);name=v.findViewById(R.id.name);details=v.findViewById(R.id.details);more=v.findViewById(R.id.more);}}
        @Override public Holder onCreateViewHolder(ViewGroup p,int type){return new Holder(getLayoutInflater().inflate(R.layout.item_file,p,false));}
        @Override public void onBindViewHolder(Holder h,int position){Entry e=visibleFiles.get(position);h.name.setText((e.directory()?"📁  ":"📄  ")+e.name());String size=e.directory()?"Папка":android.text.format.Formatter.formatShortFileSize(MainActivity.this,e.size());String date=DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(new Date(e.modified()));h.details.setText(size+"  •  "+date);boolean chosen=selected.containsKey(key(e));h.itemView.setAlpha(chosen?0.55f:1f);h.itemView.setOnClickListener(v->{if(!selected.isEmpty())toggleSelected(e);else navigate(e);});h.itemView.setOnLongClickListener(v->{toggleSelected(e);return true;});h.more.setOnClickListener(v->showActions(e));}
        @Override public int getItemCount(){return visibleFiles.size();}
    }
}
