/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_10.heuristics;

import static com.mycompany.saipops_v12_10.Constants.*;
import static com.mycompany.saipops_v12_10.Parameters.PERF_VARIABILITY_RANDOM_GENERATOR;
import com.mycompany.saipops_v12_10.constraints.Attributes;
import com.mycompany.saipops_v12_10.utils.MathUtils;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 */
public abstract class Sai_BASE_Heuristic {
     
    protected  TreeMap<String, Double>  objectiveFunctionMap;
   
    protected  TreeMap<String , Double>  neutralVariables_WithScore   = new  TreeMap<String , Double>   ();
    
    //secondary variable and the primary variables it will fix if the lowestKnownSecondaryDimension is 1 
    protected  TreeMap<String , TreeSet<String>  >  secondaryVariables_At_DimensionOne   = new  TreeMap<String , TreeSet<String>  >   ();
    protected  TreeSet<String > allFractionalSecondaryVariables = new TreeSet<String >();
    
    protected int lowestKnownPrimaryDimension = BILLION;
    protected  TreeMap<String , Double>  fractionalPrimaryVariablesWithFrequency_AtLowestDim   = new  TreeMap<String , Double>   ();
    
    public Sai_BASE_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
                      
        this. objectiveFunctionMap = objectiveFunctionMap;
                
        // populate the maps  
        for (Attributes attr: attributes){
            
            if (attr.hasFractionalNeutralVariables()){
                double score = Math.pow( TWO, TWO - attr.constraintSize);
                for (String neutralVar : attr.fractionalNeutralVariables){
                    //
                    Double currentScore =  neutralVariables_WithScore.get (neutralVar)  ;
                    if (null == currentScore)currentScore= DOUBLE_ZERO;
                    neutralVariables_WithScore.put (neutralVar,score+ currentScore)  ;
                }
            }
            
            if (attr.allSecondaryVariables.size() > ZERO){ 
                
                allFractionalSecondaryVariables.addAll( attr.fractionalSecondaryVariables);
                                          
                if (ONE == attr.secondaryDimension){
                    for (String sVar : attr.allSecondaryVariables){
                        //for every secondary var, append the list of primary variables in this constraint
                        TreeSet<String> current = secondaryVariables_At_DimensionOne.get (sVar) ;
                        if (current ==null)   current=     new TreeSet<String> ();
                        current.addAll( attr.allPrimaryVariables);
                        secondaryVariables_At_DimensionOne.put (sVar, current) ;   
                    }                    
                }                 
            }
            
                             
            if (attr.hasFractionalPrimaryVariables()){ 
                               
                if (lowestKnownPrimaryDimension > attr.primaryDimension){                    
                    lowestKnownPrimaryDimension = attr.primaryDimension;                   
                    this.fractionalPrimaryVariablesWithFrequency_AtLowestDim.clear();        
                     
                }
                                
                if (lowestKnownPrimaryDimension == attr.primaryDimension){
                    for (String var: attr.fractionalPrimaryVariables  ){
                        //
                        Double currentFreq= fractionalPrimaryVariablesWithFrequency_AtLowestDim .get ( var);
                        if (null==currentFreq)currentFreq=DOUBLE_ZERO;
                        fractionalPrimaryVariablesWithFrequency_AtLowestDim .put ( var, currentFreq + DOUBLE_ONE);   
                    }
                     
                }   
                
            } 
                      
        }//for all attrs
             
    }//end constructor method
        
    public String getBranchingVariable() {
        TreeSet<String>  candidates  ;
        
        if ( fractionalPrimaryVariablesWithFrequency_AtLowestDim.isEmpty()){            
            //Only neutral vars (no primary). Use MOM_S on neutral vars         
            candidates = getMOMS ( ) ;
        } else  candidates =   selectBranchingVariable()  ;
        
        //random tiebreak        
        String[] candidateArray = candidates.toArray(new String[ZERO]);        
        return candidateArray[ PERF_VARIABILITY_RANDOM_GENERATOR.nextInt(candidates.size())];
    }
    
    protected abstract TreeSet<String>  selectBranchingVariable  ();
    
    protected TreeSet<String>  getPrimaryOnlyVariables  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
        
        winners.addAll( this.fractionalPrimaryVariablesWithFrequency_AtLowestDim.keySet());
        winners.removeAll( this.allFractionalSecondaryVariables);
        
        return winners;        
    }
    
    // 
    private TreeSet<String>  getMOMS  (){
        TreeSet<String>  candidates   = new TreeSet<String> ();
        candidates.addAll( neutralVariables_WithScore.keySet());
        //get candidates with highest score
        return     MathUtils.getMaxObjMagn(candidates, neutralVariables_WithScore  ) ;        
    }
    
 
    
}
