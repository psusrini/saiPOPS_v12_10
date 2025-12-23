/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_10.heuristics;
    
 
import static com.mycompany.saipops_v12_10.Constants.*; 
import com.mycompany.saipops_v12_10.constraints.*;
import com.mycompany.saipops_v12_10.utils.MathUtils;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 *  
 * 
 *  
 */
public   class SaiTED_Heuristic  extends Sai_BASE_Heuristic{
    //
       
    public SaiTED_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
          
        super(attributes ,   objectiveFunctionMap) ;
          
    }//end constructor method
    
    @Override
    protected TreeSet<String>  selectBranchingVariable  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
   
        winners.addAll( getPrimaryOnlyVariables());
        
        if (this.secondaryVariables_At_DimensionOne.isEmpty() || !winners.isEmpty()){
            //same as POPS
         
            if (winners.isEmpty()){
                winners.addAll(this.fractionalPrimaryVariablesWithFrequency_AtLowestDim.keySet() );
            }

            //highest obj magn
            winners = MathUtils.getMaxObjMagn(winners, objectiveFunctionMap );

            //tie break on highest frequency
            winners = MathUtils.getMaxObjMagn (winners, this.fractionalPrimaryVariablesWithFrequency_AtLowestDim )  ;  
            
        } else {
            
            TreeSet<String> candidates = new TreeSet<String> ();
            candidates.addAll( this.fractionalPrimaryVariablesWithFrequency_AtLowestDim.keySet());

            //get objective map that has level 2 BCP objectives for dominating triggers, and 0 objective for dominated triggers
            final TreeMap<String, Double>  BCP_OBJ_MAGNITUDE_MAP = getBCP_ObjMagnMap (candidates);
            
            winners =   MathUtils.getMaxObjMagn( candidates, BCP_OBJ_MAGNITUDE_MAP);
            
            //tie break on highest frequency
            winners = MathUtils.getMaxObjMagn (winners, this.fractionalPrimaryVariablesWithFrequency_AtLowestDim )  ;  
            
        }
        
        return winners;
    }    
    
               
    private TreeMap<String, Double>   getBCP_ObjMagnMap ( TreeSet<String>  candidates){
        
        TreeMap<String, Double> modifiedObjFuncMap = new TreeMap<String, Double> ();
        
        //first fill up the map with the original objective magnitude
        for (String var: candidates ){
            modifiedObjFuncMap.put (var, Math.abs ( this.objectiveFunctionMap.get(var))) ;
        }
        
        //now run BCP at level 2 and identify dominated triggers        
        TreeSet<String> dominatedVariables = new TreeSet<String>   ();
         
        for (;;){
            int  numAdditionsInThisIteration = ZERO;
            for (String key : secondaryVariables_At_DimensionOne.keySet()){
                 
                if (dominatedVariables.contains(key))  continue;
                //
                TreeSet<String> currentImplications  = secondaryVariables_At_DimensionOne.get(key);
                TreeSet<String> copyOfcurrentImplications = new  TreeSet<String>  ();
                copyOfcurrentImplications.addAll(currentImplications);
                for (String impl: currentImplications){
                    TreeSet<String> implicationsToAdd =   secondaryVariables_At_DimensionOne.get(impl);
                    if (implicationsToAdd !=null) {
                        copyOfcurrentImplications.addAll( implicationsToAdd);
                        if (candidates.contains(key)){
                            dominatedVariables.add(impl);
                        }
                    }                    
                }        
                numAdditionsInThisIteration += (copyOfcurrentImplications.size() - currentImplications.size()) ;
                secondaryVariables_At_DimensionOne.put(key,copyOfcurrentImplications );                
            }            
            if (numAdditionsInThisIteration==ZERO) break;
        }
        
        for ( String dom:  dominatedVariables){
            modifiedObjFuncMap.put (dom, DOUBLE_ZERO );
        }
        for (String  cand: candidates){
            if (dominatedVariables.contains(cand))continue;
            double current = modifiedObjFuncMap.get (cand );
            
            //if this candidate var is also a secondary var at dim 1
            if (null!= secondaryVariables_At_DimensionOne.get(cand)){
                modifiedObjFuncMap.put (cand, current + MathUtils.objMagnSum(secondaryVariables_At_DimensionOne.get(cand) , objectiveFunctionMap) );            
            }
            
        } 
        
        return modifiedObjFuncMap;
    }
   
    
}
