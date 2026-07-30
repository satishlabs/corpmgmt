#!/bin/bash
#
# Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 
# All Rights Reserved                                                                             
# Motorola Solutions Confidential Restricted                                                      
#
build_staging_dir=<ArtifactStagingDirectory>
wrkdir=<DefaultWorkingDirectory>
branch_name='<SourceBranchName>'
image_input=$1
srv_type='<srv_type>'

image=$(echo "$image_input" | sed 's/\//\\\//g' )

if [ -f "${wrkdir}/${branch_name}_krepo.dat" ];then

    if grep "${srv_type}" "${wrkdir}/${branch_name}_krepo.dat";then

        sed -i "s/${srv_type}.*/${srv_type}-${image}/g" "${wrkdir}/${branch_name}_krepo.dat"
        if [ $? -ne 0 ];then
            echo "Repo dat file update is failed"
            exit 1
        fi
    else
        echo "${srv_type}-${image_input}" >> "${wrkdir}/${branch_name}_krepo.dat"
        if [ $? -ne 0 ];then
            echo "Repo dat file append is failed"
            exit 1
        fi

    fi
else

    echo "${srv_type}-${image_input}" >> "${wrkdir}/${branch_name}_krepo.dat"
    if [ $? -ne 0 ];then
        echo "Repo dat file append is failed"
        exit 1
    fi

fi

du -sh "${wrkdir}/${branch_name}_krepo.dat"

cp -pfv "${wrkdir}/${branch_name}_krepo.dat" "${build_staging_dir}/${branch_name}_krepo.dat"

exit 0
